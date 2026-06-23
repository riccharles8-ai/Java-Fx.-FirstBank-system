package firstbank;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public class ApplicationValidator {
    private static final Pattern NAME = Pattern.compile("[A-Za-z]{2,30}");
    private static final Pattern NIN = Pattern.compile("[A-Z0-9]{14}");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\+256\\d{9}$");
    private static final Pattern PIN = Pattern.compile("^\\d{4,6}$");

    public ValidationResult validate(FormData data) {
        ValidationResult result = new ValidationResult();

        String firstName = trim(data.firstName());
        String lastName = trim(data.lastName());
        String nationalId = trim(data.nationalId());
        String secondNationalId = trim(data.secondNationalId());
        String email = trim(data.email());
        String confirmEmail = trim(data.confirmEmail());
        String phone = trim(data.phoneNumber());
        String pin = trim(data.pin());
        String confirmPin = trim(data.confirmPin());
        String depositText = trim(data.openingDeposit());

        validateName(result, "firstName", "First Name", firstName);
        validateName(result, "lastName", "Last Name", lastName);

        if (!NIN.matcher(nationalId).matches()) {
            result.addError("nationalId", "National ID must be exactly 14 uppercase alphanumeric characters.");
        }

        if (!EMAIL.matcher(email).matches()) {
            result.addError("email", "Email must use a valid email format.");
        }
        if (!email.equals(confirmEmail)) {
            result.addError("confirmEmail", "Email and Confirm Email must match.");
        }

        if (!PHONE.matcher(phone).matches()) {
            result.addError("phoneNumber", "Phone Number must follow +256XXXXXXXXX.");
        }

        if (!PIN.matcher(pin).matches()) {
            result.addError("pin", "PIN must be numeric and 4-6 digits long.");
        } else if (pin.chars().distinct().count() == 1) {
            result.addError("pin", "PIN must not use all-identical digits.");
        }
        if (!pin.equals(confirmPin)) {
            result.addError("confirmPin", "PIN and Confirm PIN must match.");
        }

        LocalDate dob = data.dateOfBirth();
        if (dob == null) {
            result.addError("dob", "Date of Birth must be selected.");
        }

        Account account = null;
        if (isBlank(data.accountType())) {
            result.addError("accountType", "Account Type must be selected.");
        } else {
            account = AccountFactory.create(data.accountType());
        }

        Branch branch = null;
        if (isBlank(data.branch())) {
            result.addError("branch", "Branch must be selected.");
        } else {
            branch = Branch.fromDisplayName(data.branch());
        }

        long deposit = -1L;
        if (depositText.isEmpty()) {
            result.addError("openingDeposit", "Opening Deposit is required.");
        } else {
            try {
                deposit = Long.parseLong(depositText.replace(",", ""));
                if (deposit < 0) {
                    result.addError("openingDeposit", "Opening Deposit cannot be negative.");
                }
            } catch (NumberFormatException ex) {
                result.addError("openingDeposit", "Opening Deposit must be numeric.");
            }
        }

        if (account != null && deposit >= 0 && deposit < account.minimumDeposit()) {
            result.addError(
                    "openingDeposit",
                    String.format("%s accounts require at least UGX %,d.", account.getTypeName(), account.minimumDeposit()));
        }

        if (dob != null) {
            int age = Period.between(dob, LocalDate.now()).getYears();
            if (age < 18 || age > 75) {
                result.addError("dob", "Applicant age must be 18-75 inclusive.");
            } else if (account instanceof StudentAccount && (age < 18 || age > 25)) {
                result.addError("dob", "Student account applicants must be 18-25.");
            }
        }

        if (account instanceof JointAccount) {
            if (!NIN.matcher(secondNationalId).matches()) {
                result.addError("secondNationalId", "Joint accounts require a second NIN with 14 uppercase alphanumeric characters.");
            } else if (secondNationalId.equals(nationalId)) {
                result.addError("secondNationalId", "Second NIN must be different from the primary NIN.");
            }
        }

        if (result.isValid()) {
            result.setApplication(new AccountApplication(
                    firstName,
                    lastName,
                    nationalId,
                    account instanceof JointAccount ? secondNationalId : "",
                    email,
                    phone,
                    dob,
                    account,
                    branch,
                    deposit));
        }

        return result;
    }

    private void validateName(ValidationResult result, String field, String label, String value) {
        if (!NAME.matcher(value).matches()) {
            result.addError(field, label + " must contain letters only and be 2-30 characters.");
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
