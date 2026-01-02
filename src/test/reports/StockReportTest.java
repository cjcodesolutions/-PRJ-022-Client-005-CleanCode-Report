package test.reports;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import main.reports.StockReport;
import main.handlers.ReportHandler;
import main.reports.ReportRequest;

public class StockReportTest {

    @Mock
    private ReportHandler initialHandler;

    private StockReport stockReport;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        stockReport = new StockReport(initialHandler);
    }

    @Test
    public void testDisplayReport() {
        doAnswer(invocation -> {
            ReportRequest request = invocation.getArgument(0);
            request.setProcessedData("formattedData", "Stock report data");
            return null;
        }).when(initialHandler).handleRequest(any(ReportRequest.class));

        stockReport.generateReport();

        // Redirecting System.out to a ByteArrayOutputStream to capture print statements
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        stockReport.displayReport();

        String expectedOutput = "Stock report data\n";
        assertEquals(expectedOutput.trim(), outContent.toString().trim());
    }
}
