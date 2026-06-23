package firstbank;

public class StudentAccount extends Account {
    public StudentAccount() {
        super("Student", "Applicant age must be 18-25");
    }

    @Override
    public long minimumDeposit() {
        return 10_000L;
    }
}
