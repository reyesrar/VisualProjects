import java.io.IOException;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Semaphore;

public class PoolManager {
    private static PoolManager instance = null;
    private Pool pool;
    private Map<String, Boolean> dbCreated;
    private Map<String, Semaphore> dbSemaphores;
    private final int MAX_WAIT_TIME = 5000;

    protected PoolManager() {
        pool = Pool.getPoolInstance();
        dbCreated = new HashMap<>();
        dbSemaphores = new HashMap<>();
    }

    public static synchronized PoolManager getInstance() {
        if (instance == null) {
            instance = new PoolManager();
        }
        return instance;
    }

    public void loadAllConfig(String configPath, String poolPath) throws IOException {
        pool.loadConfig(poolPath);
        PoolConnection.loadConfig(configPath);

        for (String dbName : PoolConnection.getDBNames()) {
            dbSemaphores.put(dbName, new Semaphore(pool.NMC, true));
        }
    }

    private void createConnection(String database) throws SQLException {
        String[] data = PoolConnection.getInfo(database);
        if (data == null) {
            throw new SQLException("Database not configured: " + database);
        }

        int connectionQuantity = Math.min(pool.NIC, pool.NMC - pool.AC);

        for (int i = 0; i < connectionQuantity; i++) {
            try {
                PoolConnection connection = new PoolConnection();
                connection.toConnect(DriverManager.getConnection(
                        "jdbc:postgresql://localhost:5432/" + data[0],
                        data[1],
                        data[2]));
                pool.pushConnection(connection);
                pool.AC++;
            } catch (SQLException e) {
                throw new SQLException("Connection failed to '" + database + "': " + e.getMessage(), e);
            }
        }
        dbCreated.put(database, true);
    }

    public PoolConnection getConnection(String database) throws InterruptedException, SQLException {
        if (!dbCreated.containsKey(database)) {
            synchronized (this) {
                if (!dbCreated.containsKey(database)) {
                    createConnection(database);
                }
            }
        }

        Semaphore dbSemaphore = dbSemaphores.get(database);
        if (dbSemaphore == null) {
            throw new SQLException("No semaphore for database: " + database);
        }

        if (!dbSemaphore.tryAcquire(MAX_WAIT_TIME, java.util.concurrent.TimeUnit.MILLISECONDS)) {
            throw new InterruptedException("Timeout waiting for connection to: " + database);
        }

        return searchConnection(database);
    }

    private synchronized PoolConnection searchConnection(String database) throws SQLException {
        PoolConnection connection = null;
        int attempts = 0;

        while (attempts < pool.getSize() * 2) {
            if (pool.isConnectionEmpty()) {
                createConnection(database);
            }

            connection = pool.popConnection();
            if (connection == null)
                break;

            try {
                String dbName = connection.returnConnection().getCatalog();
                if (dbName != null && dbName.equals(database)) {
                    return connection;
                }
                pool.pushConnection(connection);
            } catch (SQLException e) {
                pool.AC--;
            }
            attempts++;
        }
        return createNewConnection(database);
    }

    private PoolConnection createNewConnection(String database) throws SQLException {
        if (pool.AC >= pool.NMC) {
            throw new SQLException("Connection pool exhausted for: " + database);
        }

        String[] data = PoolConnection.getInfo(database);
        if (data == null) {
            throw new SQLException("Database not configured: " + database);
        }

        PoolConnection connection = new PoolConnection();
        connection.toConnect(DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/" + data[0],
                data[1],
                data[2]));
        pool.AC++;
        return connection;
    }

    public synchronized void releaseConnection(PoolConnection connection) {
        if (connection != null) {
            try {
                String dbName = connection.returnConnection().getCatalog();
                pool.pushConnection(connection);
                Semaphore dbSemaphore = dbSemaphores.get(dbName);
                if (dbSemaphore != null) {
                    dbSemaphore.release();
                }
                notifyAll();
            } catch (SQLException e) {
                pool.AC--;
            }
        }
    }

    public void closeConnection() throws SQLException {
        pool.closeConnection();
        dbCreated.clear();
        dbSemaphores.clear();
    }
}