import java.sql.SQLException;

public class ThreadComponent extends Thread {
    private final PoolManager poolManager;
    private final String database;
    private final ResultCollector results;

    public ThreadComponent(PoolManager poolManager, String database, ResultCollector results) {
        this.poolManager = poolManager;
        this.database = database;
        this.results = results;
    }

    @Override
    public void run() {
        PoolConnection poolConn = null;
        try {
            poolConn = poolManager.getConnection(database);

            Thread.sleep(1);

            results.recordSuccess();
        } catch (InterruptedException | SQLException e) {
            results.recordFailure();
        } finally {
            if (poolConn != null) {
                poolManager.releaseConnection(poolConn);
            }
        }
    }
}