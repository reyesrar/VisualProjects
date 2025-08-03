import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/test";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "reyes1011";

    public static void main(String[] args) throws Exception {
        int[] intervals = { 10, 100, 1000, 10000, 100000 };
        for (int batchSize : intervals) {
            System.out.println("\n--- Testing with " + batchSize + " connections ---");
            stressTestConnections(batchSize);
        }
    }

    private static void stressTestConnections(int batchSize) throws InterruptedException {
        Thread[] threads = new Thread[batchSize];
        final int[] successCount = { 0 };
        final int[] failCount = { 0 };

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < batchSize; i++) {
            threads[i] = new Thread(() -> {
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                    System.out.println("Connection successful");
                    synchronized (successCount) {
                        successCount[0]++;
                    }
                } catch (SQLException e) {
                    System.out.println("Connection failed");
                    synchronized (failCount) {
                        failCount[0]++;
                    }
                }
            });
            threads[i].start();
        }

        for (int i = 0; i < batchSize; i++) {
            threads[i].join();
        }

        long elapsed = System.currentTimeMillis() - startTime;

        System.out.println("\n--- Results ---");
        System.out.println("Completed connections: " + successCount[0]);
        System.out.println("Failed connections: " + failCount[0]);
        System.out.println("Elapsed time (ms): " + elapsed);
    }
}