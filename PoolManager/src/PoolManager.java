import java.io.IOException;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class PoolManager {
    private static PoolManager instance = null;
    private Pool pool;
    private Map<String, Boolean> dbCreated;

    protected PoolManager() {
        pool = Pool.getPoolInstance();
        dbCreated = new HashMap<>();
    }

    public static PoolManager getInstance() {
        if (instance == null) {
            instance = new PoolManager();
        }
        return instance;
    }

    public void loadAllConfig(String configPath) throws IOException {
        PoolConnection.loadConfig(configPath);
    }

    public void setPoolConfig(int maxConnections, int initialConnections, int incrementSize) {
        pool.NMC = maxConnections;
        pool.NIC = initialConnections;
        pool.NC = incrementSize;
    }

    private void createConnections(String database) throws SQLException {
        int remaining = pool.NMC - pool.getTotalConnections();
        if (remaining <= 0)
            return;

        int toCreate = (pool.getTotalConnections() == 0) ? Math.min(pool.NIC, remaining) : Math.min(pool.NC, remaining);

        String[] dbInfo = PoolConnection.getInfo(database);
        if (dbInfo == null) {
            throw new SQLException("Database configuration not found: " + database);
        }

        for (int i = 0; i < toCreate; i++) {
            PoolConnection conn = new PoolConnection();
            conn.toConnect(DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/" + dbInfo[0],
                    dbInfo[1],
                    dbInfo[2]));
            pool.pushConnection(conn);
            pool.incrementTotalConnections();
        }
        dbCreated.put(database, true);
    }

    public synchronized PoolConnection getConnection(String database) throws InterruptedException, SQLException {
        if (pool.getTotalConnections() < pool.NMC && (pool.isConnectionEmpty() || !dbCreated.containsKey(database))) {
            createConnections(database);
        }

        PoolConnection conn = null;
        while (conn == null) {
            conn = pool.popConnection();
            if (conn == null) {
                wait();
            }
        }
        return conn;
    }

    public synchronized void releaseConnection(PoolConnection connection) {
        if (connection != null) {
            pool.pushConnection(connection);
            notifyAll();
        }
    }

    public void closeAllConnections() throws SQLException {
        pool.closeAllConnections();
        dbCreated.clear();
    }
}