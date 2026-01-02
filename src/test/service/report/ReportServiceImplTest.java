package test.service.report;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Scanner;

import main.factory.ReportFactory;
import main.reports.*;
import main.service.report.ReportServiceImpl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ReportServiceImplTest {

    @Mock
    private ReportFactory reportFactory;

    @InjectMocks
    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testHandleReportGeneration_DailySalesReport() {
        Scanner scanner = new Scanner("1\n2024-06-12\n");

        DailySalesReport report = mock(DailySalesReport.class);
        when(reportFactory.createReport("DailySales")).thenReturn(report);

        reportService.handleReportGeneration(scanner);

        verify(report).setDate("2024-06-12");
        verify(report).generateReport();
        verify(report).displayReport();
    }

    @Test
    void testHandleReportGeneration_ReshelvedItemsReport() {
        Scanner scanner = new Scanner("2\n2024-06-12\n");

        ReshelvedItemsReport report = mock(ReshelvedItemsReport.class);
        when(reportFactory.createReport("ReshelvedItems")).thenReturn(report);

        reportService.handleReportGeneration(scanner);

        verify(report).setDate("2024-06-12");
        verify(report).generateReport();
        verify(report).displayReport();
    }

    @Test
    void testHandleReportGeneration_ReorderStockReport() {
        Scanner scanner = new Scanner("3\n");

        ReorderStockReport report = mock(ReorderStockReport.class);
        when(reportFactory.createReport("ReorderStock")).thenReturn(report);

        reportService.handleReportGeneration(scanner);

        verify(report).generateReport();
        verify(report).displayReport();
    }

    @Test
    void testHandleReportGeneration_StockReport() {
        Scanner scanner = new Scanner("4\n");

        StockReport report = mock(StockReport.class);
        when(reportFactory.createReport("Stock")).thenReturn(report);

        reportService.handleReportGeneration(scanner);

        verify(report).generateReport();
        verify(report).displayReport();
    }

    @Test
    void testHandleReportGeneration_BillReport_WithDate() {
        Scanner scanner = new Scanner("5\n2024-06-12\n");

        BillReport report = mock(BillReport.class);
        when(reportFactory.createReport("Bill")).thenReturn(report);

        reportService.handleReportGeneration(scanner);

        verify(report).setDate("2024-06-12");
        verify(report).generateReport();
        verify(report).displayReport();
    }

    @Test
    void testHandleReportGeneration_BillReport_WithoutDate() {
        Scanner scanner = new Scanner("5\n\n");

        BillReport report = mock(BillReport.class);
        when(reportFactory.createReport("Bill")).thenReturn(report);

        reportService.handleReportGeneration(scanner);

        verify(report, never()).setDate(anyString());
        verify(report).generateReport();
        verify(report).displayReport();
    }

    @Test
    void testHandleReportGeneration_ReturnToMainMenu() {
        Scanner scanner = new Scanner("6\n");

        reportService.handleReportGeneration(scanner);

        verify(reportFactory, never()).createReport(anyString());
    }

    @Test
    void testHandleReportGeneration_InvalidChoice() {
        Scanner scanner = new Scanner("7\n6\n");

        reportService.handleReportGeneration(scanner);

        verify(reportFactory, never()).createReport(anyString());
    }

}
