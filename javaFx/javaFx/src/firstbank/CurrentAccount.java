package firstbank;

public class CurrentAccount extends Account {
    public CurrentAccount() {
        super("Current", "Overdraft allowed, no interest");
    }

    @Override
    public long minimumDeposit() {
        return 200_000L;
    }
}
