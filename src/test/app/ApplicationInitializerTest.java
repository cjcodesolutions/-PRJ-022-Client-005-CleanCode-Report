package test.app;

import main.observer.StockReplenishmentObserver;
import main.scheduler.*;
import main.app.ApplicationContext;
import main.app.ApplicationInitializer;
import main.domain.dao.*;
import main.factory.*;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;

import static org.mockito.Mockito.*;

class ApplicationInitializerTest {

    @Mock
    private ApplicationContext context;

    @Mock
    private Connection dbConnect;

    @Mock
    private StockDAO stockDAO;

    @Mock
    private ShelvesDAO shelvesDAO;

    @Mock
    private BillFactory billFactory;

    @Mock
    private BillDAO billDAO;

    @Mock
    private ItemDAO itemDAO;

    @Mock
    private TransactionFactory transactionFactory;

    @Mock
    private ReportFactory reportFactory;

    @Mock
    private ReplenishShelvesImpl replenishShelves;

    @Mock
    private StockReplenishmentObserver stockObserver;

    @Mock
    private ExpirationCheckScheduler expirationCheckScheduler;

    @Mock
    private EndOfDayShelfReplenisher endOfDayReplenisher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setting fields directly using reflection if no setters are available
        setField(context, "dbConnect", dbConnect);
        setField(context, "stockDAO", stockDAO);
        setField(context, "shelvesDAO", shelvesDAO);
        setField(context, "billFactory", billFactory);
        setField(context, "billDAO", billDAO);
        setField(context, "itemDAO", itemDAO);
        setField(context, "transactionFactory", transactionFactory);
        setField(context, "reportFactory", reportFactory);
        setField(context, "replenishShelves", replenishShelves);
        setField(context, "stockObserver", stockObserver);
        setField(context, "expirationCheckScheduler", expirationCheckScheduler);
        setField(context, "endOfDayReplenisher", endOfDayReplenisher);
    }

    @Test
    void testInitialize() {
        ApplicationInitializer initializer = new ApplicationInitializer(context);
        initializer.initialize();

        // Verify that the expected methods were called
        verify(stockDAO).addObserver(any(StockReplenishmentObserver.class));
        assertNotNull(context.replenishShelves);
        assertNotNull(context.stockObserver);
        assertNotNull(context.expirationCheckScheduler);
        assertNotNull(context.endOfDayReplenisher);
        assertNotNull(context.billingFacade);
        assertNotNull(context.reportFacade);
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
