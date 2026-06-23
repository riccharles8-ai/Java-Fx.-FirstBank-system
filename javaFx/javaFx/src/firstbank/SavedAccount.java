package firstbank;

public class SavedAccount {
    private final String accountNumber;
    private final AccountApplication application;

    public SavedAccount(String accountNumber, AccountApplication application) {
        this.accountNumber = accountNumber;
        this.application = application;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountApplication getApplication() {
        return application;
    }

    public String formattedRecord() {
        return String.format(
                "ACC: %s | %s | %s | %s | DOB %s | %s | Deposit %,d | %s",
                accountNumber,
                application.getFullName(),
                application.getAccount().getTypeName(),
                application.getBranch().getDisplayName(),
                application.getDateOfBirth(),
                application.getPhoneNumber(),
                application.getOpeningDeposit(),
                application.getEmail());
    }
}
