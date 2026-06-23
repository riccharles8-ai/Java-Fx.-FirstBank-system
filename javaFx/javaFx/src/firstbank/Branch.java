package firstbank;

public enum Branch {
    KAMPALA("Kampala", "KLA"),
    GULU("Gulu", "GUL"),
    MBARARA("Mbarara", "MBA"),
    JINJA("Jinja", "JIN"),
    MBALE("Mbale", "MBL");

    private final String displayName;
    private final String code;

    Branch(String displayName, String code) {
        this.displayName = displayName;
        this.code = code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCode() {
        return code;
    }

    public static Branch fromDisplayName(String name) {
        for (Branch branch : values()) {
            if (branch.displayName.equals(name)) {
                return branch;
            }
        }
        throw new IllegalArgumentException("Unsupported branch: " + name);
    }
}
