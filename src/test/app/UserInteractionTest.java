package test.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import main.app.ApplicationContext;
import main.app.UserInteraction;
import main.facade.*;

import java.lang.reflect.Field;
import java.util.Scanner;

import static org.mockito.Mockito.*;

class UserInteractionTest {

    @Mock
    private ApplicationContext context;
    @Mock
    private BillingFacade billingFacade;
    @Mock
    private ReportFacade reportFacade;

    @InjectMocks
    private UserInteraction userInteraction;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Assign the mocked facades to the context
        context.billingFacade = billingFacade;
        context.reportFacade = reportFacade;
    }

    @Test
    void testRun_Billing() {
        Scanner scanner = new Scanner("1\n3\n"); // Choose billing, then exit
        userInteraction = new UserInteraction(context);

        // Inject the mock scanner into userInteraction
        setScanner(userInteraction, scanner);

        userInteraction.run();

        verify(billingFacade).handleBilling(scanner);
        verify(reportFacade, never()).handleReportGeneration(any());
    }

    @Test
    void testRun_ReportGeneration() {
        Scanner scanner = new Scanner("2\n3\n"); // Choose report generation, then exit
        userInteraction = new UserInteraction(context);

        // Inject the mock scanner into userInteraction
        setScanner(userInteraction, scanner);

        userInteraction.run();

        verify(reportFacade).handleReportGeneration(scanner);
        verify(billingFacade, never()).handleBilling(any());
    }

    @Test
    void testRun_Exit() {
        Scanner scanner = new Scanner("3\n"); // Choose exit
        userInteraction = new UserInteraction(context);

        // Inject the mock scanner into userInteraction
        setScanner(userInteraction, scanner);

        userInteraction.run();

        verify(billingFacade, never()).handleBilling(any());
        verify(reportFacade, never()).handleReportGeneration(any());
    }

    @Test
    void testRun_InvalidChoice() {
        Scanner scanner = new Scanner("7\n3\n"); // Invalid choice, then exit
        userInteraction = new UserInteraction(context);

        // Inject the mock scanner into userInteraction
        setScanner(userInteraction, scanner);

        userInteraction.run();

        verify(billingFacade, never()).handleBilling(any());
        verify(reportFacade, never()).handleReportGeneration(any());
    }

    private void setScanner(UserInteraction userInteraction, Scanner scanner) {
        // Use reflection to set the scanner field
        try {
            Field scannerField = UserInteraction.class.getDeclaredField("scanner");
            scannerField.setAccessible(true);
            scannerField.set(userInteraction, scanner);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
