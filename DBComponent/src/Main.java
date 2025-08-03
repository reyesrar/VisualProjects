import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.Properties;
import java.io.FileInputStream;

public class Main {
    public static void main(String[] args) {
        try {
            PoolManager.getInstance().loadAllConfig("data/config.properties", "data/pool.properties");

            runningConnections(10);
            runningConnections(100);
            runningConnections(1000);
            runningConnections(10000);
            runningConnections(100000);

            PoolManager.getInstance().closeConnection();
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void runningConnections(int connectionCount)
            throws InterruptedException, IOException, SQLException {
        Properties poolProps = new Properties();
        poolProps.load(new FileInputStream("data/pool.properties"));

        int nmc = Integer.parseInt(poolProps.getProperty("NMC"));

        ExecutorService executor = Executors.newFixedThreadPool(nmc);
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < connectionCount; i++) {
            executor.execute(new ThreadComponent(new DBComponent()));
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);

        long endTime = System.currentTimeMillis();
        System.out.printf("Connections: %,d | Completed: %,d | Failed: %,d | Time: %,d ms%n",
                connectionCount,
                ThreadComponent.completed,
                ThreadComponent.failed,
                endTime - startTime);

        ThreadComponent.completed = ThreadComponent.failed = 0;
    }
}