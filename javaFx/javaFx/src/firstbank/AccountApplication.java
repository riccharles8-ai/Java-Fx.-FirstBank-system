package firstbank;

import java.time.LocalDate;

public class AccountApplication {
    private final String firstName;
    private final String lastName;
    private final String nationalId;
    private final String secondNationalId;
    private final String email;
    private final String phoneNumber;
    private final LocalDate dateOfBirth;
    private final Account account;
    private final Branch branch;
    private final long openingDeposit;

    public AccountApplication(
            String firstName,
            String lastName,
            String nationalId,
            String secondNationalId,
            String email,
            String phoneNumber,
            LocalDate dateOfBirth,
            Account account,
            Branch branch,
            long openingDeposit) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalId = nationalId;
        this.secondNationalId = secondNationalId;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.account = account;
        this.branch = branch;
        this.openingDeposit = openingDeposit;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return lastName + " " + firstName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getSecondNationalId() {
        return secondNationalId;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public Account getAccount() {
        return account;
    }

    public Branch getBranch() {
        return branch;
    }

    public long getOpeningDeposit() {
        return openingDeposit;
    }
}
