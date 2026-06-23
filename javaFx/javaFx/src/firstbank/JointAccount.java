package firstbank;

public class JointAccount extends Account {
    public JointAccount() {
        super("Joint", "Requires a second NIN");
    }

    @Override
    public long minimumDeposit() {
        return 100_000L;
    }
}
