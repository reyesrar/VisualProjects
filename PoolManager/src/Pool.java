import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Pool {
    private List<PoolConnection> availableConnections;
    private static Pool instance = null;
    public int NMC, NC, NIC;
    private int totalConnections = 0;

    private Pool() {
        availableConnections = new ArrayList<>();
    }

    public static Pool getPoolInstance() {
        if (instance == null) {
            instance = new Pool();
        }
        return instance;
    }

    public int getTotalConnections() {
        return totalConnections;
    }

    public void pushConnection(PoolConnection connection) {
        availableConnections.add(0, connection);
    }

    public PoolConnection popConnection() {
        if (availableConnections.isEmpty())
            return null;
        return availableConnections.remove(availableConnections.size() - 1);
    }

    public boolean isConnectionEmpty() {
        return availableConnections.isEmpty();
    }

    public int getSize() {
        return availableConnections.size();
    }

    public void incrementTotalConnections() {
        totalConnections++;
    }

    public void closeAllConnections() throws SQLException {
        for (PoolConnection conn : availableConnections) {
            conn.close();
        }
        availableConnections.clear();
        totalConnections = 0;
    }
}