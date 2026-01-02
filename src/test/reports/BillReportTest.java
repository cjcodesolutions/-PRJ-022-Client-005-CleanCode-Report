package test.reports;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import main.handlers.ReportHandler;
import main.reports.BillReport;
import main.reports.ReportRequest;

public class BillReportTest {

    @Mock
    private ReportHandler initialHandler;

    private BillReport billReport;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        billReport = new BillReport(initialHandler);
    }

    @Test
    public void testSetDate() {
        String testDate = "2023-01-01";
        billReport.setDate(testDate);

        // Using reflection to verify that the date was set correctly
        String reportDate = getReportDate(billReport);
        assertEquals(testDate, reportDate);
    }

    @Test
    public void testDisplayReport() {
        String testDate = "2023-01-01";
        billReport.setDate(testDate);

        doAnswer(invocation -> {
            ReportRequest request = invocation.getArgument(0);
            request.setProcessedData("formattedData", "Report for date: " + request.getParameter("reportDate"));
            return null;
        }).when(initialHandler).handleRequest(any(ReportRequest.class));

        billReport.generateReport();

        // Redirecting System.out to a ByteArrayOutputStream to capture print statements
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        billReport.displayReport();

        String expectedOutput = "Report for date: 2023-01-01\n";
        assertEquals(expectedOutput.trim(), outContent.toString().trim());
    }
    
    // Helper method to access the private reportDate field for testing purposes
    private String getReportDate(BillReport report) {
        try {
            // Using reflection to access the private reportDate field
            Field dateField = BillReport.class.getDeclaredField("reportDate");
            dateField.setAccessible(true);
            return (String) dateField.get(report);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
