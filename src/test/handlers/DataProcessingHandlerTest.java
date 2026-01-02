package test.handlers;

import main.handlers.DataProcessingHandler;
import main.reports.ReportRequest;
import main.strategies.report.ReportProcessingStrategyImpl;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.mockito.Mockito.*;

class DataProcessingHandlerTest {

    @Mock
    private ReportProcessingStrategyImpl processingStrategy;

    @Mock
    private ReportRequest request;

    @InjectMocks
    private DataProcessingHandler handler;

    @Test
    void testProcess_ShouldContinue() {
        MockitoAnnotations.openMocks(this);

        when(request.shouldContinue()).thenReturn(true);

        handler.handleRequest(request);

        verify(processingStrategy, times(1)).processData(request);
    }

    @Test
    void testProcess_ShouldNotContinue() {
        MockitoAnnotations.openMocks(this);

        when(request.shouldContinue()).thenReturn(false);

        handler.handleRequest(request);

        verify(processingStrategy, never()).processData(any());
    }
}
