package ovh.ramus.database;

import ovh.ramus.exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connections and schema initialization
 */
public class DatabaseManager {
    private static String dbPath;


    public static DatabaseManager initialize(String path) throws DatabaseException {
        dbPath = path;

        DatabaseManager databaseManager = new DatabaseManager();
        databaseManager.createTables();
        return databaseManager;
    }

    public Connection getConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to database: " + e.getMessage(), e);
        }
    }

    private void createTables() throws DatabaseException {
        String createSalonTable = """
                    CREATE TABLE IF NOT EXISTS salon (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        number_of_stations INTEGER NOT NULL,
                        owner_id INTEGER NOT NULL
                )
            """;

        String createPersonTable = """
                    CREATE TABLE IF NOT EXISTS person (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        salon_id INTEGER,
                        name TEXT NOT NULL,
                        role TEXT NOT NULL,
                        FOREIGN KEY (salon_id) REFERENCES salon(id)
                    )
                """;

        String createServiceTable = """
                    CREATE TABLE IF NOT EXISTS service (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        service_name TEXT NOT NULL UNIQUE,
                        price REAL NOT NULL
                    )
                """;

        String createReservationTable = """
                    CREATE TABLE IF NOT EXISTS reservation (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        salon_id INTEGER NOT NULL,
                        date_time TEXT NOT NULL,
                        service_id INTEGER NOT NULL,
                        employee_id INTEGER NOT NULL,
                        client_id INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        FOREIGN KEY (salon_id) REFERENCES salon(id),
                        FOREIGN KEY (service_id) REFERENCES service(id),
                        FOREIGN KEY (employee_id) REFERENCES person(id),
                        FOREIGN KEY (client_id) REFERENCES person(id)
                    )
                """;


        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createSalonTable);
            stmt.execute(createPersonTable);
            stmt.execute(createServiceTable);
            stmt.execute(createReservationTable);

        } catch (SQLException e) {
            throw new DatabaseException("Failed to create tables: " + e.getMessage(), e);
        }
    }

    public void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                // Log error but don't throw exception
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
