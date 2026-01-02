package test.scheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import main.scheduler.DatabaseReshelvingEventLogger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.mockito.Mockito.*;

class DatabaseReshelvingEventLoggerTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @InjectMocks
    private DatabaseReshelvingEventLogger eventLogger;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
    }

    @Test
    void testLogReshelvingEvent() throws SQLException {
        String itemCode = "001";
        int quantity = 10;

        eventLogger.logReshelvingEvent(itemCode, quantity);

        verify(statement).setString(1, itemCode);
        verify(statement).setInt(2, quantity);
        verify(statement).executeUpdate();
        verify(statement).close();
    }

    @Test
    void testLogReshelvingEvent_SQLException() throws SQLException {
        String itemCode = "001";
        int quantity = 10;
        doThrow(new SQLException("Test SQLException")).when(statement).executeUpdate();

        eventLogger.logReshelvingEvent(itemCode, quantity);

        verify(statement).setString(1, itemCode);
        verify(statement).setInt(2, quantity);
        verify(statement).executeUpdate();
        verify(statement).close();
    }
}
