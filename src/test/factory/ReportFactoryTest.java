package test.factory;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;

import main.domain.dao.StockDAO;
import main.factory.ReportFactory;
import main.handlers.AbstractReportHandler;
import main.handlers.DataFetchingHandler;
import main.handlers.DataFormattingHandler;
import main.handlers.DataProcessingHandler;
import main.handlers.ReportHandler;
import main.reports.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;

public class ReportFactoryTest {

    @Mock
    private Connection connection;

    @Mock
    private StockDAO stockDAO;

    private ReportFactory reportFactory;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        reportFactory = new ReportFactory(connection, stockDAO);
    }

    @Test
    public void testCreateReport_Bill() {
        Report report = reportFactory.createReport("Bill");
        assertNotNull(report);
        assertTrue(report instanceof BillReport);
    }

    @Test
    public void testCreateReport_DailySales() {
        Report report = reportFactory.createReport("DailySales");
        assertNotNull(report);
        assertTrue(report instanceof DailySalesReport);
    }

    @Test
    public void testCreateReport_ReorderStock() {
        Report report = reportFactory.createReport("ReorderStock");
        assertNotNull(report);
        assertTrue(report instanceof ReorderStockReport);
    }

    @Test
    public void testCreateReport_ReshelvedItems() {
        Report report = reportFactory.createReport("ReshelvedItems");
        assertNotNull(report);
        assertTrue(report instanceof ReshelvedItemsReport);
    }

    @Test
    public void testCreateReport_Stock() {
        Report report = reportFactory.createReport("Stock");
        assertNotNull(report);
        assertTrue(report instanceof StockReport);
    }

    @Test
    public void testCreateReport_UnknownType() {
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> reportFactory.createReport("UnknownType"),
                "Expected createReport() to throw, but it didn't"
        );
        assertTrue(thrown.getMessage().contains("Unknown report type: UnknownType"));
    }

    @Test
    public void testGetReportHandlerChain() throws Exception {
        ReportHandler handlerChain = reportFactory.getReportHandlerChain();
        assertNotNull(handlerChain);

        // Verify the handler chain using reflection
        verifyHandlerChain(handlerChain, DataFetchingHandler.class, DataProcessingHandler.class, DataFormattingHandler.class);
    }

    private void verifyHandlerChain(ReportHandler handlerChain, Class<?>... expectedHandlerClasses) throws Exception {
        ReportHandler currentHandler = handlerChain;
        for (Class<?> expectedClass : expectedHandlerClasses) {
            assertNotNull(currentHandler);
            assertTrue(expectedClass.isInstance(currentHandler));

            // Access the nextHandler field from the AbstractReportHandler class
            Field nextHandlerField = AbstractReportHandler.class.getDeclaredField("nextHandler");
            nextHandlerField.setAccessible(true);
            currentHandler = (ReportHandler) nextHandlerField.get(currentHandler);
        }
        assertNull(currentHandler); // Ensure the last handler's next handler is null
    }
}
