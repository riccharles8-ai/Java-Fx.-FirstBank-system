package firstbank;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class AccessAccountRepository implements AccountRepository {
    private final Path databasePath;

    public AccessAccountRepository(Path databasePath) {
        this.databasePath = databasePath;
    }

    @Override
    public SavedAccount save(AccountApplication application) throws SQLException {
        ensureDriverAvailable();
        try (Connection connection = DriverManager.getConnection(connectionString())) {
            connection.setAutoCommit(false);
            try {
                createTables(connection);
                int sequence = nextSequence(connection, application.getBranch(), LocalDate.now().getYear());
                String accountNumber = String.format(
                        "%s-%d-%06d",
                        application.getBranch().getCode(),
                        LocalDate.now().getYear(),
                        sequence);
                insertOrUpdateClient(connection, application);
                insertApplication(connection, accountNumber, application);
                connection.commit();
                return new SavedAccount(accountNumber, application);
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    private String connectionString() {
        return "jdbc:ucanaccess://" + databasePath.toAbsolutePath() + ";newDatabaseVersion=V2010";
    }

    private void ensureDriverAvailable() throws SQLException {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "UCanAccess JDBC driver not found. Add ucanaccess.jar and its dependency jars to the classpath.",
                    ex);
        }
    }

    private void createTables(Connection connection) throws SQLException {
        executeIgnoringExisting(connection,
                "CREATE TABLE AccountCounters ("
                        + "branchCode TEXT(3) NOT NULL, "
                        + "accountYear INTEGER NOT NULL, "
                        + "lastSequence INTEGER NOT NULL)");
        executeIgnoringExisting(connection,
                "CREATE TABLE AccountApplications ("
                        + "accountNumber TEXT(20) NOT NULL, "
                        + "firstName TEXT(30) NOT NULL, "
                        + "lastName TEXT(30) NOT NULL, "
                        + "nationalId TEXT(14) NOT NULL, "
                        + "secondNationalId TEXT(14), "
                        + "email TEXT(120) NOT NULL, "
                        + "phoneNumber TEXT(13) NOT NULL, "
                        + "dateOfBirth DATETIME NOT NULL, "
                        + "accountType TEXT(30) NOT NULL, "
                        + "branch TEXT(30) NOT NULL, "
                        + "openingDeposit LONG NOT NULL, "
                        + "createdAt DATETIME NOT NULL)");
        executeIgnoringExisting(connection,
                "CREATE TABLE Clients ("
                        + "nationalId TEXT(14) NOT NULL PRIMARY KEY, "
                        + "firstName TEXT(30) NOT NULL, "
                        + "lastName TEXT(30) NOT NULL, "
                        + "email TEXT(120) NOT NULL, "
                        + "phoneNumber TEXT(13) NOT NULL, "
                        + "dateOfBirth DATETIME NOT NULL, "
                        + "createdAt DATETIME NOT NULL)");
    }

    private void executeIgnoringExisting(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException ex) {
            String message = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
            if (!message.contains("already exists") && !message.contains("already in use")) {
                throw ex;
            }
        }
    }

    private int nextSequence(Connection connection, Branch branch, int year) throws SQLException {
        String select = "SELECT lastSequence FROM AccountCounters WHERE branchCode = ? AND accountYear = ?";
        try (PreparedStatement statement = connection.prepareStatement(select)) {
            statement.setString(1, branch.getCode());
            statement.setInt(2, year);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int next = resultSet.getInt(1) + 1;
                    try (PreparedStatement update = connection.prepareStatement(
                            "UPDATE AccountCounters SET lastSequence = ? WHERE branchCode = ? AND accountYear = ?")) {
                        update.setInt(1, next);
                        update.setString(2, branch.getCode());
                        update.setInt(3, year);
                        update.executeUpdate();
                    }
                    return next;
                }
            }
        }

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO AccountCounters (branchCode, accountYear, lastSequence) VALUES (?, ?, ?)")) {
            insert.setString(1, branch.getCode());
            insert.setInt(2, year);
            insert.setInt(3, 1);
            insert.executeUpdate();
        }
        return 1;
    }

    private void insertApplication(Connection connection, String accountNumber, AccountApplication application) throws SQLException {
        String sql = "INSERT INTO AccountApplications "
                + "(accountNumber, firstName, lastName, nationalId, secondNationalId, email, phoneNumber, "
                + "dateOfBirth, accountType, branch, openingDeposit, createdAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            statement.setString(2, application.getFirstName());
            statement.setString(3, application.getLastName());
            statement.setString(4, application.getNationalId());
            statement.setString(5, application.getSecondNationalId());
            statement.setString(6, application.getEmail());
            statement.setString(7, application.getPhoneNumber());
            statement.setDate(8, java.sql.Date.valueOf(application.getDateOfBirth()));
            statement.setString(9, application.getAccount().getTypeName());
            statement.setString(10, application.getBranch().getDisplayName());
            statement.setLong(11, application.getOpeningDeposit());
            statement.setTimestamp(12, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            statement.executeUpdate();
        }
    }

    private void insertOrUpdateClient(Connection connection, AccountApplication application) throws SQLException {
        String updateSql = "UPDATE Clients SET firstName = ?, lastName = ?, email = ?, phoneNumber = ?, dateOfBirth = ?, createdAt = ? "
                + "WHERE nationalId = ?";
        try (PreparedStatement update = connection.prepareStatement(updateSql)) {
            update.setString(1, application.getFirstName());
            update.setString(2, application.getLastName());
            update.setString(3, application.getEmail());
            update.setString(4, application.getPhoneNumber());
            update.setDate(5, java.sql.Date.valueOf(application.getDateOfBirth()));
            update.setTimestamp(6, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            update.setString(7, application.getNationalId());
            int rowsAffected = update.executeUpdate();
            if (rowsAffected > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO Clients "
                + "(nationalId, firstName, lastName, email, phoneNumber, dateOfBirth, createdAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
            insert.setString(1, application.getNationalId());
            insert.setString(2, application.getFirstName());
            insert.setString(3, application.getLastName());
            insert.setString(4, application.getEmail());
            insert.setString(5, application.getPhoneNumber());
            insert.setDate(6, java.sql.Date.valueOf(application.getDateOfBirth()));
            insert.setTimestamp(7, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            insert.executeUpdate();
        }
    }
}

