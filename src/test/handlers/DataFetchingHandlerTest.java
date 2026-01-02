package test.handlers;

import main.handlers.DataFetchingHandler;
import main.reports.ReportRequest;
import main.strategies.report.DatabaseReportFetchingStrategyImpl;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.mockito.Mockito.*;

class DataFetchingHandlerTest {

    @Mock
    private DatabaseReportFetchingStrategyImpl fetchingStrategy;

    @Mock
    private ReportRequest request;

    @InjectMocks
    private DataFetchingHandler handler;

    @Test
    void testProcess_FetchDataIsCalled() {
        MockitoAnnotations.openMocks(this);

        // IMPORTANT: allow chain to proceed
        when(request.shouldContinue()).thenReturn(true);

        handler.handleRequest(request);

        verify(fetchingStrategy, times(1)).fetchData(request);
    }
}
