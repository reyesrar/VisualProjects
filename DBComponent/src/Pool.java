import java.io.File;
import java.io.FileReader;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.io.IOException;

public class Pool {
    private List<PoolConnection> availableConnections;
    private static Pool instance = null;
    public int NMC, NC, NIC, AC;

    private Pool() {
        availableConnections = new ArrayList<>();
    }

    public static synchronized Pool getPoolInstance() {
        if (instance == null) {
            instance = new Pool();
        }
        return instance;
    }

    public synchronized void loadConfig(String path) throws IOException {
        try {
            Properties p = new Properties();
            p.load(new FileReader(new File(path)));
            NMC = Integer.parseInt(p.getProperty("NMC"));
            NIC = Integer.parseInt(p.getProperty("NIC"));
            NC = Integer.parseInt(p.getProperty("NC"));
        } catch (IOException e) {
            throw new IOException("Pool config not found: " + path, e);
        }
    }

    public synchronized void pushConnection(PoolConnection connection) {
        if (connection != null) {
            availableConnections.add(0, connection);
            notifyAll();
        }
    }

    public synchronized PoolConnection popConnection() {
        return availableConnections.isEmpty() ? null : availableConnections.remove(availableConnections.size() - 1);
    }

    public synchronized boolean isConnectionEmpty() {
        return availableConnections.isEmpty();
    }

    public synchronized int getSize() {
        return availableConnections.size();
    }

    public synchronized void closeConnection() throws SQLException {
        for (PoolConnection pc : availableConnections) {
            try {
                if (!pc.returnConnection().isClosed()) {
                    pc.returnConnection().close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
        availableConnections.clear();
        AC = 0;
    }
}