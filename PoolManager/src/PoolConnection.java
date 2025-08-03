import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;

public class PoolConnection {
    private Connection connection;
    private static String[] users;
    private static String[] passwords;
    private static String[] databases;

    public PoolConnection() {
    }

    public static void loadConfig(String path) throws IOException {
        try {
            Properties p = new Properties();
            p.load(new FileReader(new File(path)));
            users = p.getProperty("user").split(",");
            passwords = p.getProperty("password").split(",");
            databases = p.getProperty("database").split(",");
        } catch (IOException e) {
            throw new IOException("Properties file not found.");
        }
    }

    public static String[] getInfo(String dbname) {
        for (int i = 0; i < databases.length; i++) {
            if (databases[i].equals(dbname)) {
                return new String[] { databases[i], users[i], passwords[i] };
            }
        }
        return null;
    }

    public static String[] getDBNames() {
        return databases;
    }

    public void toConnect(Connection connection) {
        this.connection = connection;
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}