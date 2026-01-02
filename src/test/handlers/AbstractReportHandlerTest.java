package test.handlers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import main.handlers.AbstractReportHandler;
import main.handlers.ReportHandler;
import main.reports.ReportRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;

public class AbstractReportHandlerTest {

    private AbstractReportHandler handler;
    private AbstractReportHandler nextHandler;

    @Mock
    private ReportRequest reportRequest;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        // Anonymous subclass of AbstractReportHandler for testing
        handler = new AbstractReportHandler() {
            @Override
            protected void process(ReportRequest request) {
                // Simulate processing
            }
        };

        // Another anonymous subclass to act as the next handler
        nextHandler = new AbstractReportHandler() {
            @Override
            protected void process(ReportRequest request) {
                // Simulate processing
            }
        };
    }

    @Test
    public void testSetNextHandler() throws Exception {
        handler.setNextHandler(nextHandler);

        // Use reflection to access the private nextHandler field
        Field nextHandlerField = AbstractReportHandler.class.getDeclaredField("nextHandler");
        nextHandlerField.setAccessible(true);
        ReportHandler retrievedNextHandler = (ReportHandler) nextHandlerField.get(handler);

        assertEquals(nextHandler, retrievedNextHandler);
    }

    @Test
    public void testHandleRequest_ShouldContinue() {
        when(reportRequest.shouldContinue()).thenReturn(true);

        handler.setNextHandler(nextHandler);
        handler.handleRequest(reportRequest);

        verify(reportRequest, times(3)).shouldContinue();
    }

    @Test
    public void testHandleRequest_ShouldNotContinue() {
        when(reportRequest.shouldContinue()).thenReturn(false);

        handler.handleRequest(reportRequest);

        verify(reportRequest, times(1)).shouldContinue();
    }
}
