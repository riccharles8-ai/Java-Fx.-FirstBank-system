package firstbank;

public final class AccountFactory {
    private AccountFactory() {
    }

    public static Account create(String accountType) {
        if ("Savings".equals(accountType)) {
            return new SavingsAccount();
        }
        if ("Current".equals(accountType)) {
            return new CurrentAccount();
        }
        if ("Fixed Deposit".equals(accountType)) {
            return new FixedDepositAccount();
        }
        if ("Student".equals(accountType)) {
            return new StudentAccount();
        }
        if ("Joint".equals(accountType)) {
            return new JointAccount();
        }
        throw new IllegalArgumentException("Unsupported account type: " + accountType);
    }
}
