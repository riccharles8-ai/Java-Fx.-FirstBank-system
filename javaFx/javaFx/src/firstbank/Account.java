package firstbank;

public abstract class Account {
    private final String typeName;
    private final String specialRule;

    protected Account(String typeName, String specialRule) {
        this.typeName = typeName;
        this.specialRule = specialRule;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getSpecialRule() {
        return specialRule;
    }

    public abstract long minimumDeposit();
}
