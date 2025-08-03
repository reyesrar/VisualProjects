import java.io.FileInputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        PoolManager poolManager = PoolManager.getInstance();

        try {
            Properties poolProps = new Properties();
            poolProps.load(new FileInputStream("./data/pool.properties"));

            int nmc = Integer.parseInt(poolProps.getProperty("NMC"));
            int nic = Integer.parseInt(poolProps.getProperty("NIC"));
            int nc = Integer.parseInt(poolProps.getProperty("NC"));
            poolManager.setPoolConfig(nmc, nic, nc);

            poolManager.loadAllConfig("./data/config.properties");
        } catch (IOException e) {
            System.err.println("Error loading config files: " + e.getMessage());
            return;
        } catch (NumberFormatException e) {
            System.err.println("Invalid number in properties file: " + e.getMessage());
            return;
        }

        int[] testSizes = { 10, 100, 1000, 10000, 100000 };
        for (int size : testSizes) {
            System.out.println("\n--- Running with " + size + " threads ---");
            runTest(poolManager, size);
        }
    }

    private static void runTest(PoolManager poolManager, int threadCount) {
        ResultCollector results = new ResultCollector();
        ThreadComponent[] threads = new ThreadComponent[threadCount];

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new ThreadComponent(poolManager, "test", results);
            threads[i].start();
        }

        for (ThreadComponent thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                System.err.println("Thread interrupted: " + e.getMessage());
            }
        }

        long elapsed = System.currentTimeMillis() - startTime;

        System.out.println("Successful connections: " + results.getSuccessCount());
        System.out.println("Failed connections: " + results.getFailureCount());
        System.out.println("Elapsed time: " + elapsed + " ms");

        try {
            poolManager.closeAllConnections();
        } catch (SQLException e) {
            System.err.println("Error closing connections: " + e.getMessage());
        }
    }
}