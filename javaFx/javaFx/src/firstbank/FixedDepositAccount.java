package firstbank;

public class FixedDepositAccount extends Account {
    public FixedDepositAccount() {
        super("Fixed Deposit", "Locked term, highest interest");
    }

    @Override
    public long minimumDeposit() {
        return 1_000_000L;
    }
}
