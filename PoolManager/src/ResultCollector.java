public class ResultCollector {
    private int successCount = 0;
    private int failCount = 0;

    public synchronized void recordSuccess() {
        successCount++;
    }

    public synchronized void recordFailure() {
        failCount++;
    }

    public synchronized int getSuccessCount() {
        return successCount;
    }

    public synchronized int getFailureCount() {
        return failCount;
    }

    public synchronized void reset() {
        successCount = 0;
        failCount = 0;
    }
}