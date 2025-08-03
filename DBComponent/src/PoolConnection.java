import java.sql.Connection;
import java.util.Properties;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class PoolConnection {
    private Connection connection;
    private static String[] users;
    private static String[] passwords;
    private static String[] databases;

    public PoolConnection() {
    }

    public static synchronized void loadConfig(String path) throws IOException {
        try {
            Properties p = new Properties();
            p.load(new FileReader(new File(path)));
            users = p.getProperty("user").split(",");
            passwords = p.getProperty("password").split(",");
            databases = p.getProperty("database").split(",");
        } catch (IOException e) {
            throw new IOException("Properties files not found: " + path);
        }
    }

    public static synchronized String[] getInfo(String dbname) {
        if (databases == null)
            return null;

        for (int i = 0; i < databases.length; i++) {
            if (databases[i].equals(dbname)) {
                return new String[] { databases[i], users[i], passwords[i] };
            }
        }
        return null;
    }

    public static synchronized String[] getDBNames() {
        return databases != null ? databases.clone() : new String[0];
    }

    public void toConnect(Connection connection) {
        this.connection = connection;
    }

    public Connection returnConnection() {
        return connection;
    }

    public String getQuery(String queryFile, String queryName) throws IOException {
        Properties p = new Properties();
        try {
            p.load(new FileReader(new File(queryFile)));
            String query = p.getProperty(queryName);
            if (query == null) {
                throw new IOException("Query not found: " + queryName);
            }
            return query;
        } catch (IOException e) {
            throw new IOException("Error reading query file: " + queryFile, e);
        }
    }

    public ResultSet execute(String sqlQuery) throws SQLException {
        Statement st = connection.createStatement();
        return st.executeQuery(sqlQuery);
    }
}