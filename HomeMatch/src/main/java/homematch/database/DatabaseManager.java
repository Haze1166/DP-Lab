package homematch.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    // 1. Singleton Instance
    private static volatile DatabaseManager instance;
    private Connection connection;
    private final String url = "jdbc:sqlite:homematch.db";

    // Private constructor
    private DatabaseManager() {
        try {
            connection = DriverManager.getConnection(url);
            initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Failed to connect to SQLite: " + e.getMessage());
        }
    }

    // Double-checked locking Singleton
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeDatabase() {
        String createPropertiesTable = "CREATE TABLE IF NOT EXISTS properties ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "title TEXT NOT NULL,"
                + "type TEXT NOT NULL,"
                + "price REAL NOT NULL,"
                + "bedrooms INTEGER NOT NULL);";
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createPropertiesTable);
        } catch (SQLException e) {
            System.err.println("DB Initialization Error: " + e.getMessage());
        }
    }
}