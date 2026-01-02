package test.app;

import main.app.ApplicationContext;
import main.database.DatabaseConnection;
import main.scheduler.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class ApplicationContextTest {

    @Mock
    private DatabaseConnection dbConnection;

    @Mock
    private Connection dbConnect;

    @Mock
    private ExpirationCheckScheduler expirationCheckScheduler;

    @Mock
    private EndOfDayShelfReplenisher endOfDayReplenisher;

    @Mock
    private ExecutorService executorService;

    private ApplicationContext applicationContext;

    @BeforeEach
    void setUp() throws SQLException, NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.openMocks(this);

        // Mock the DatabaseConnection and its connection
        when(dbConnection.getConnection()).thenReturn(dbConnect);

        // Initialize ApplicationContext
        applicationContext = new ApplicationContext();

        // Use reflection to set the internal fields
        setField(applicationContext, "dbConnection", dbConnection);
        setField(applicationContext, "dbConnect", dbConnect);
        setField(applicationContext, "executorService", executorService);
        setField(applicationContext, "expirationCheckScheduler", expirationCheckScheduler);
        setField(applicationContext, "endOfDayReplenisher", endOfDayReplenisher);
    }

    private void setField(Object target, String fieldName, Object value) throws NoSuchFieldException, IllegalAccessException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testInitialization() {
        // Verify DAOs initialization
        assertNotNull(applicationContext.itemDAO);
        assertNotNull(applicationContext.billDAO);
        assertNotNull(applicationContext.stockDAO);
        assertNotNull(applicationContext.shelvesDAO);

        // Verify factories initialization
        assertNotNull(applicationContext.billFactory);
        assertNotNull(applicationContext.transactionFactory);
        assertNotNull(applicationContext.reportFactory);

        // Verify scheduler initialization
        assertNotNull(applicationContext.expirationCheckScheduler);
        assertNotNull(applicationContext.endOfDayReplenisher);
    }

    @Test
    void testShutdown() throws SQLException {
        applicationContext.shutdown();

        // Verify database connection closure
        verify(dbConnect, times(1)).close();
        verify(dbConnection, times(1)).closeConnection();

        // Verify scheduled tasks shutdown
        verify(expirationCheckScheduler, times(1)).shutdown();
        verify(endOfDayReplenisher, times(1)).shutdown();

        // Verify executor service shutdown
        verify(executorService, times(1)).shutdownNow();
    }
}
