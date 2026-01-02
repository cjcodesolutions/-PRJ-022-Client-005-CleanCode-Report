package test.reports;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import main.reports.ReshelvedItemsReport;
import main.handlers.ReportHandler;
import main.reports.ReportRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class ReshelvedItemsReportTest {

    @Mock
    private ReportHandler initialHandler;

    private ReshelvedItemsReport reshelvedItemsReport;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        reshelvedItemsReport = new ReshelvedItemsReport(initialHandler);
    }

    @Test
    public void testSetDate() {
        String testDate = "2023-01-01";
        reshelvedItemsReport.setDate(testDate);

        // Using reflection to verify that the date was set correctly
        String reportDate = getReportDate(reshelvedItemsReport);
        assertEquals(testDate, reportDate);
    }

    @Test
    public void testDisplayReport() {
        String testDate = "2023-01-01";
        reshelvedItemsReport.setDate(testDate);

        doAnswer(invocation -> {
            ReportRequest request = invocation.getArgument(0);
            request.setProcessedData("formattedData", "Reshelved items report for date: " + request.getParameter("reportDate"));
            return null;
        }).when(initialHandler).handleRequest(any(ReportRequest.class));

        reshelvedItemsReport.generateReport();

        // Redirecting System.out to a ByteArrayOutputStream to capture print statements
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        reshelvedItemsReport.displayReport();


        String expectedOutput = "Reshelved items report for date: 2023-01-01\n";
        assertEquals(expectedOutput.trim(), outContent.toString().trim());
    }

    private String getReportDate(ReshelvedItemsReport report) {
        try {
            Field dateField = ReshelvedItemsReport.class.getDeclaredField("reportDate");
            dateField.setAccessible(true);
            return (String) dateField.get(report);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
