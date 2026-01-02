package test.facade;
import static org.mockito.Mockito.*;

import java.util.Scanner;
import main.service.billing.BillingService;
import main.service.report.ReportService;
import main.facade.ShoppingFacadeImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class ShoppingFacadeImplTest {

    @Mock
    private BillingService billingService;
    @Mock
    private ReportService reportService;
    @Mock
    private Scanner scanner;

    private ShoppingFacadeImpl shoppingFacade;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        shoppingFacade = new ShoppingFacadeImpl(billingService, reportService);
    }

    @Test
    void testHandleBilling() {
        shoppingFacade.handleBilling(scanner);
        verify(billingService).handleBilling(scanner);
    }

    @Test
    void testHandleReportGeneration() {
        shoppingFacade.handleReportGeneration(scanner);
        verify(reportService).handleReportGeneration(scanner);
    }
}
