package firstbank;

import java.time.LocalDate;

public class FormData {
    private final String firstName;
    private final String lastName;
    private final String nationalId;
    private final String secondNationalId;
    private final String email;
    private final String confirmEmail;
    private final String phoneNumber;
    private final String pin;
    private final String confirmPin;
    private final LocalDate dateOfBirth;
    private final String accountType;
    private final String branch;
    private final String openingDeposit;

    public FormData(
            String firstName,
            String lastName,
            String nationalId,
            String secondNationalId,
            String email,
            String confirmEmail,
            String phoneNumber,
            String pin,
            String confirmPin,
            LocalDate dateOfBirth,
            String accountType,
            String branch,
            String openingDeposit) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalId = nationalId;
        this.secondNationalId = secondNationalId;
        this.email = email;
        this.confirmEmail = confirmEmail;
        this.phoneNumber = phoneNumber;
        this.pin = pin;
        this.confirmPin = confirmPin;
        this.dateOfBirth = dateOfBirth;
        this.accountType = accountType;
        this.branch = branch;
        this.openingDeposit = openingDeposit;
    }

    public String firstName() {
        return firstName;
    }

    public String lastName() {
        return lastName;
    }

    public String nationalId() {
        return nationalId;
    }

    public String secondNationalId() {
        return secondNationalId;
    }

    public String email() {
        return email;
    }

    public String confirmEmail() {
        return confirmEmail;
    }

    public String phoneNumber() {
        return phoneNumber;
    }

    public String pin() {
        return pin;
    }

    public String confirmPin() {
        return confirmPin;
    }

    public LocalDate dateOfBirth() {
        return dateOfBirth;
    }

    public String accountType() {
        return accountType;
    }

    public String branch() {
        return branch;
    }

    public String openingDeposit() {
        return openingDeposit;
    }
}
