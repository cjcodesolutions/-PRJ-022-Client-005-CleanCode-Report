package test.reports;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import main.handlers.ReportHandler;
import main.reports.DailySalesReport;
import main.reports.ReportRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class DailySalesReportTest {

    @Mock
    private ReportHandler initialHandler;

    private DailySalesReport dailySalesReport;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        dailySalesReport = new DailySalesReport(initialHandler);
    }

    @Test
    public void testSetDate() {
        String testDate = "2023-01-01";
        dailySalesReport.setDate(testDate);

        // Using reflection to verify that the date was set correctly
        String reportDate = getReportDate(dailySalesReport);
        assertEquals(testDate, reportDate);
    }

    @Test
    public void testDisplayReport() {
        String testDate = "2023-01-01";
        dailySalesReport.setDate(testDate);

        doAnswer(invocation -> {
            ReportRequest request = invocation.getArgument(0);
            request.setProcessedData("formattedData", "Daily sales report for date: " + request.getParameter("reportDate"));
            return null;
        }).when(initialHandler).handleRequest(any(ReportRequest.class));

        dailySalesReport.generateReport();

        // Redirecting System.out to a ByteArrayOutputStream to capture print statements
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        dailySalesReport.displayReport();

        String expectedOutput = "Daily sales report for date: 2023-01-01\n";
        assertEquals(expectedOutput.trim(), outContent.toString().trim());
    }

    private String getReportDate(DailySalesReport report) {
        try {
            Field dateField = DailySalesReport.class.getDeclaredField("reportDate");
            dateField.setAccessible(true);
            return (String) dateField.get(report);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
