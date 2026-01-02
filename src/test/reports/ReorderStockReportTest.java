package test.reports;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import main.handlers.ReportHandler;
import main.reports.ReorderStockReport;
import main.reports.ReportRequest;


public class ReorderStockReportTest {

    @Mock
    private ReportHandler initialHandler;

    private ReorderStockReport reorderStockReport;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        reorderStockReport = new ReorderStockReport(initialHandler);
    }

    @Test
    public void testDisplayReport() {
        doAnswer(invocation -> {
            ReportRequest request = invocation.getArgument(0);
            request.setProcessedData("formattedData", "Reorder stock report data");
            return null;
        }).when(initialHandler).handleRequest(any(ReportRequest.class));

        reorderStockReport.generateReport();

        // Redirecting System.out to a ByteArrayOutputStream to capture print statements
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        reorderStockReport.displayReport();

        String expectedOutput = "Reorder stock report data\n";
        assertEquals(expectedOutput.trim(), outContent.toString().trim());
    }
}
