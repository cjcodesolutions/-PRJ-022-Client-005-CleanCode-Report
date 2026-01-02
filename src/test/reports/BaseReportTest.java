package test.reports;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import main.handlers.ReportHandler;
import main.reports.BaseReport;
import main.reports.ReportRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class BaseReportTest {

    @Mock
    private ReportHandler initialHandler;

    private TestReport testReport;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        testReport = new TestReport(initialHandler);
    }

    @Test
    public void testGenerateReport_WithNoData() {
        doAnswer(invocation -> {
            ReportRequest request = invocation.getArgument(0);
            request.setProcessedData("formattedData", "No data to display.");
            return null;
        }).when(initialHandler).handleRequest(any(ReportRequest.class));

        testReport.generateReport();

        // Verifying the processed data
        assertEquals("No data to display.", testReport.getProcessedData("formattedData"));
    }

    @Test
    public void testGenerateReport_WithData() {
        doAnswer(invocation -> {
            ReportRequest request = invocation.getArgument(0);
            request.setProcessedData("testKey", "testValue");
            return null;
        }).when(initialHandler).handleRequest(any(ReportRequest.class));

        testReport.generateReport();

        // Verifying the processed data
        assertEquals("testValue", testReport.getProcessedData("testKey"));
    }

    // TestReport is a concrete class that extends BaseReport for testing purposes
    private static class TestReport extends BaseReport {
        public TestReport(ReportHandler initialHandler) {
            super(initialHandler);
        }

        @Override
        protected String getReportType() {
            return "TestReport";
        }

        @Override
        protected void customizeReportRequest(ReportRequest request) {
            request.setProcessedData("testKey", "testValue");
        }

        @Override
        public void displayReport() {
            // Do nothing
        }

        public String getProcessedData(String key) {
            return getRequest().getProcessedData(key);
        }
    }
}
