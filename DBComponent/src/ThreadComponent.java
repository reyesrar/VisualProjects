import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;

public class ThreadComponent extends Thread {
    static int completed;
    static int failed;
    private DBComponent db;

    public ThreadComponent(DBComponent db) {
        this.db = db;
    }

    public synchronized static void incrementCompleted() {
        completed++;
    }

    public synchronized static void incrementFailed() {
        failed++;
    }

    @Override
    public void run() {
        ResultSet rs = null;
        Random random = new Random();

        try {
            String[] dbNames = PoolConnection.getDBNames();
            if (dbNames == null || dbNames.length == 0) {
                throw new SQLException("No databases configured");
            }

            int dbIndex = random.nextInt(dbNames.length);
            db.setDB(dbIndex);

            String queryFile;
            String queryName;
            if (dbIndex == 0) {
                queryFile = "data/query.properties";
                queryName = "userdni.getOne";
            } else {
                queryFile = "data/queryx.properties";
                queryName = "anotheruser.getOne";
            }

            boolean done = false;
            int retries = 0;
            while (!done && retries < 10) {
                try {
                    rs = db.exeQuery(queryFile, queryName);
                    done = true;

                } catch (SQLException e) {
                    if (e.getMessage().contains("timeout") ||
                            e.getMessage().contains("Connection")) {
                        Thread.sleep(100);
                        retries++;
                    } else {
                        throw e;
                    }
                } finally {
                    if (rs != null) {
                        try {
                            rs.close();
                        } catch (SQLException e) {
                            System.out.println("Error closing ResultSet: " + e.getMessage());
                        }
                        rs = null;
                    }
                }
            }

            if (done) {
                incrementCompleted();
            } else {
                incrementFailed();
            }
        } catch (Exception e) {
            incrementFailed();
            System.out.println("Thread error: " + e.getMessage());
        } finally {
            db.releaseConnection();
        }
    }
}