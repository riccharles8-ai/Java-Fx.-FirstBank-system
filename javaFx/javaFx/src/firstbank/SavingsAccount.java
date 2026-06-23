package firstbank;

public class SavingsAccount extends Account {
    public SavingsAccount() {
        super("Savings", "Earns interest, no overdraft");
    }

    @Override
    public long minimumDeposit() {
        return 50_000L;
    }
}
