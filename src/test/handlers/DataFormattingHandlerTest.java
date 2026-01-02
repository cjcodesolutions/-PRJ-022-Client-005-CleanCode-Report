package test.handlers;

import main.handlers.DataFormattingHandler;
import main.reports.ReportRequest;
import main.strategies.report.ReportFormattingStrategyImpl;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.mockito.Mockito.*;

class DataFormattingHandlerTest {

    @Mock
    private ReportFormattingStrategyImpl formattingStrategy;

    @Mock
    private ReportRequest request;

    @InjectMocks
    private DataFormattingHandler handler;

    @Test
    void testProcess_ShouldContinue() {
        MockitoAnnotations.openMocks(this);

        when(request.shouldContinue()).thenReturn(true);

        handler.handleRequest(request);

        verify(formattingStrategy, times(1)).formatData(request);
    }

    @Test
    void testProcess_ShouldNotContinue() {
        MockitoAnnotations.openMocks(this);

        when(request.shouldContinue()).thenReturn(false);

        handler.handleRequest(request);

        verify(formattingStrategy, never()).formatData(any());
    }
}
