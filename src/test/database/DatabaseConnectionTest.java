package test.database;

import main.database.DatabaseConnection;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

public class DatabaseConnectionTest {
    private Connection connection;

    @BeforeEach
    public void setUp() {
        // Reset the singleton instance for testing purposes
        resetSingleton(DatabaseConnection.class, "instance");

        // Ensure a fresh instance is used for each test
        DatabaseConnection databaseConnection = DatabaseConnection.getInstance();
        connection = databaseConnection.getConnection();
    }

    @AfterEach
    public void tearDown() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Test
    public void testSingletonInstance() {
        DatabaseConnection instance1 = DatabaseConnection.getInstance();
        DatabaseConnection instance2 = DatabaseConnection.getInstance();
        assertSame(instance1, instance2, "Instances should be the same (singleton pattern)");
    }

    @Test
    public void testConnectionNotNull() {
        assertNotNull(connection, "Connection should not be null");
    }

    @Test
    public void testConnectionIsValid() {
        try {
            boolean valid = connection.isValid(2);
            System.out.println("Connection valid status: " + valid);
            assertTrue(valid, "Connection should be valid");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException thrown while checking if connection is valid: " + e.getMessage());
        }
    }

    @Test
    public void testConnectionIsClosed() {
        try {
            connection.close();
            assertTrue(connection.isClosed(), "Connection should be closed");
        } catch (SQLException e) {
            fail("SQLException thrown while closing connection: " + e.getMessage());
        }
    }

    private void resetSingleton(Class<?> clazz, String fieldName) {
        try {
            Field instance = clazz.getDeclaredField(fieldName);
            instance.setAccessible(true);
            instance.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset singleton instance", e);
        }
    }
}
