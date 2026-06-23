package firstbank;

import java.sql.SQLException;

public interface AccountRepository {
    SavedAccount save(AccountApplication application) throws SQLException;
}
