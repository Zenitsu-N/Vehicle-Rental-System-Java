import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager.java
 * Handles connection, initialization, and CRUD operations for the SQLite database.
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:rental.db";

    static {
        try {
            // Load the SQLite JDBC Driver class
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found in classpath!");
            e.printStackTrace();
        }
    }

    /**
     * Gets a connection to the SQLite database.
     *
     * @return Connection object.
     * @throws SQLException if a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Initializes the SQLite database by running DDL from schema.sql.
     * Falls back to a default query if schema.sql cannot be loaded.
     */
    public static void initializeDatabase() {
        String sql = "";
        try {
            if (Files.exists(Paths.get("schema.sql"))) {
                sql = new String(Files.readAllBytes(Paths.get("schema.sql")));
            } else {
                // Fallback SQLite schema creation
                sql = "CREATE TABLE IF NOT EXISTS vehicles (\n" +
                      "    vehicle_id TEXT PRIMARY KEY,\n" +
                      "    model TEXT NOT NULL,\n" +
                      "    base_rate REAL NOT NULL,\n" +
                      "    is_available INTEGER NOT NULL DEFAULT 1,\n" +
                      "    type TEXT NOT NULL\n" +
                      ");";
            }

            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {
                // SQLite supports executing multiple statements separated by semicolons if batching,
                // but since it's a simple script, we execute it directly.
                stmt.executeUpdate(sql);
                System.out.println("Database tables initialized successfully.");
            }
        } catch (IOException | SQLException e) {
            System.err.println("Error initializing database schema:");
            e.printStackTrace();
        }
    }

    /**
     * Inserts a new vehicle into the database.
     *
     * @param vehicle The vehicle to insert.
     * @throws SQLException if a database access error or duplicate key occurs.
     */
    public static void insertVehicle(Vehicle vehicle) throws SQLException {
        String query = "INSERT INTO vehicles (vehicle_id, model, base_rate, is_available, type) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, vehicle.getVehicleId());
            pstmt.setString(2, vehicle.getModel());
            pstmt.setDouble(3, vehicle.getBaseRate());
            pstmt.setInt(4, vehicle.isAvailable() ? 1 : 0);
            
            String type = "";
            if (vehicle instanceof Car) {
                type = "Car";
            } else if (vehicle instanceof Bike) {
                type = "Bike";
            }
            pstmt.setString(5, type);

            pstmt.executeUpdate();
        }
    }

    /**
     * Fetches all available vehicles from the database.
     *
     * @return A list of available vehicles.
     * @throws SQLException if a database access error occurs.
     */
    public static List<Vehicle> fetchAvailableVehicles() throws SQLException {
        List<Vehicle> availableVehicles = new ArrayList<>();
        String query = "SELECT * FROM vehicles WHERE is_available = 1";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                String id = rs.getString("vehicle_id");
                String model = rs.getString("model");
                double baseRate = rs.getDouble("base_rate");
                String type = rs.getString("type");
                
                Vehicle vehicle;
                if ("Car".equalsIgnoreCase(type)) {
                    vehicle = new Car(id, model, baseRate, true);
                } else {
                    vehicle = new Bike(id, model, baseRate, true);
                }
                availableVehicles.add(vehicle);
            }
        }
        return availableVehicles;
    }

    /**
     * Fetches a specific vehicle by ID (regardless of availability).
     *
     * @param vehicleId The ID of the vehicle.
     * @return The Vehicle object, or null if not found.
     * @throws SQLException if a database access error occurs.
     */
    public static Vehicle fetchVehicleById(String vehicleId) throws SQLException {
        String query = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, vehicleId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("vehicle_id");
                    String model = rs.getString("model");
                    double baseRate = rs.getDouble("base_rate");
                    boolean isAvailable = rs.getInt("is_available") == 1;
                    String type = rs.getString("type");
                    
                    if ("Car".equalsIgnoreCase(type)) {
                        return new Car(id, model, baseRate, isAvailable);
                    } else {
                        return new Bike(id, model, baseRate, isAvailable);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Updates the availability status of a vehicle.
     *
     * @param vehicleId The ID of the vehicle to update.
     * @param isAvailable The new availability status.
     * @throws SQLException if a database access error occurs, or if the vehicle doesn't exist.
     */
    public static void updateVehicleAvailability(String vehicleId, boolean isAvailable) throws SQLException {
        String query = "UPDATE vehicles SET is_available = ? WHERE vehicle_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, isAvailable ? 1 : 0);
            pstmt.setString(2, vehicleId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No vehicle found with ID: " + vehicleId);
            }
        }
    }
}
