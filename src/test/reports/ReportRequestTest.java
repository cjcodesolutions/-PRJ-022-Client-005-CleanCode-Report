package test.reports;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.domain.model.Transaction;
import main.reports.ReportRequest;

public class ReportRequestTest {

    private ReportRequest reportRequest;

    @BeforeEach
    public void setUp() {
        reportRequest = new ReportRequest("TestReport");
    }

    @Test
    public void testReportType() {
        assertEquals("TestReport", reportRequest.getReportType());
        reportRequest.reset("NewReportType");
        assertEquals("NewReportType", reportRequest.getReportType());
    }

    @Test
    public void testParameters() {
        reportRequest.setParameter("key1", "value1");
        assertEquals("value1", reportRequest.getParameter("key1"));

        reportRequest.reset("TestReport");
        assertNull(reportRequest.getParameter("key1"));
    }

    @Test
    public void testTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction());
        reportRequest.setTransactions(transactions);
        assertEquals(transactions, reportRequest.getTransactions());

        reportRequest.reset("TestReport");
        assertNull(reportRequest.getTransactions());
    }

    @Test
    public void testProcessedData() {
        reportRequest.setProcessedData("key1", "value1");
        assertEquals("value1", reportRequest.getProcessedData("key1"));

        reportRequest.reset("TestReport");
        assertNull(reportRequest.getProcessedData("key1"));
    }

    @Test
    public void testShouldContinue() {
        assertTrue(reportRequest.shouldContinue());
        reportRequest.setShouldContinue(false);
        assertFalse(reportRequest.shouldContinue());

        reportRequest.reset("TestReport");
        assertTrue(reportRequest.shouldContinue());
    }

    @Test
    public void testReset() {
        reportRequest.setParameter("key1", "value1");
        reportRequest.setProcessedData("key2", "value2");
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction());
        reportRequest.setTransactions(transactions);
        reportRequest.setShouldContinue(false);

        reportRequest.reset("NewReportType");

        assertEquals("NewReportType", reportRequest.getReportType());
        assertTrue(reportRequest.shouldContinue());
        assertNull(reportRequest.getTransactions());
        assertNull(reportRequest.getParameter("key1"));
        assertNull(reportRequest.getProcessedData("key2"));
    }
}
