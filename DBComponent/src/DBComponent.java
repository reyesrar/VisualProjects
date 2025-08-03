import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBComponent {
    private int dbIndex;
    private PoolManager poolManager;
    private PoolConnection currentConnection;

    public DBComponent() {
        this.poolManager = PoolManager.getInstance();
    }

    public void setDB(int index) {
        this.dbIndex = index;
    }

    public ResultSet exeQuery(String queryFile, String queryName)
            throws SQLException, InterruptedException, IOException {

        releaseConnection();

        String[] dbNames = PoolConnection.getDBNames();
        if (dbIndex < 0 || dbIndex >= dbNames.length) {
            throw new SQLException("Invalid database index: " + dbIndex);
        }

        String database = dbNames[dbIndex];
        currentConnection = poolManager.getConnection(database);
        String query = currentConnection.getQuery(queryFile, queryName);

        try {
            return currentConnection.execute(query);
        } catch (SQLException e) {
            releaseConnection();
            throw e;
        }
    }

    public void releaseConnection() {
        if (currentConnection != null) {
            poolManager.releaseConnection(currentConnection);
            currentConnection = null;
        }
    }
}