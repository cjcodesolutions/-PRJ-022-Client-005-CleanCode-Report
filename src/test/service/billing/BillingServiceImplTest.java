package test.service.billing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

import main.domain.dao.*;
import main.domain.model.*;
import main.scheduler.ReplenishShelves;
import main.service.billing.BillingServiceImpl;
import main.factory.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BillingServiceImplTest {

    @Mock
    private BillFactory billFactory;
    @Mock
    private BillDAO billDAO;
    @Mock
    private StockDAO stockDAO;
    @Mock
    private ShelvesDAO shelvesDAO;
    @Mock
    private ReplenishShelves replenishShelves;
    @Mock
    private ItemDAO itemDAO;
    @Mock
    private TransactionFactory transactionFactory;

    @InjectMocks
    private BillingServiceImpl billingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testHandleBilling_withValidInput() {
        // Set up the mock objects and their behaviors
        Scanner scanner = new Scanner("001\n1\ndone\n10\n10\n100\n");

        Item item = new Item("001", "Milk", 100);
        when(itemDAO.findItemByCode("001")).thenReturn(item);
        when(stockDAO.getTotalAvailableQuantity("001")).thenReturn(10);

        Transaction transaction = new Transaction();
        when(transactionFactory.createTransaction()).thenReturn(transaction);

        Bill bill = new Bill.BillBuilder().withBillDate(new Date()).build();
        when(billFactory.createBill()).thenReturn(bill);

        // Invoke the method under test
        billingService.handleBilling(scanner);
        verify(itemDAO).findItemByCode("001");
        verify(stockDAO).getTotalAvailableQuantity("001");
        verify(transactionFactory, times(2)).createTransaction();
        verify(billDAO).saveBill(any(Bill.class));
    }

    @Test
    void testHandleBilling_withInvalidItemCode() {
        // Set up the mock objects and their behaviors
        Scanner scanner = new Scanner("00123\ninvalid_item\ndone\n");

        when(itemDAO.findItemByCode("invalid_item")).thenReturn(null);

        // Invoke the method under test
        billingService.handleBilling(scanner);

        verify(itemDAO).findItemByCode("invalid_item");
        verify(billDAO, never()).saveBill(any(Bill.class));
    }

    @Test
    void testHandleBilling_withInsufficientStock() {
        Scanner scanner = new Scanner("001\n5\ndone\n");

        Item item = new Item("001", "Milk", 100);
        when(itemDAO.findItemByCode("001")).thenReturn(item);
        when(stockDAO.getTotalAvailableQuantity("001")).thenReturn(2);

        billingService.handleBilling(scanner);

        verify(itemDAO).findItemByCode("001");
        verify(stockDAO).getTotalAvailableQuantity("001");
        verify(billDAO, never()).saveBill(any(Bill.class));
    }

    @Test
    void testPromptForDiscount_validInput() {
        Scanner scanner = new Scanner("20\n");
        double discount = billingService.promptForDiscount(scanner);
        assertEquals(20.0, discount);
    }

    @Test
    void testPromptForDiscount_invalidInput() {
        Scanner scanner = new Scanner("abc\n20\n");
        double discount = billingService.promptForDiscount(scanner);
        assertEquals(20.0, discount);
    }

    @Test
    void testPromptForDiscount_outOfRangeInput() {
        Scanner scanner = new Scanner("150\n20\n");
        double discount = billingService.promptForDiscount(scanner);
        assertEquals(20.0, discount);
    }

    @Test
    void testPromptForCashReceived_validInput() {
        Scanner scanner = new Scanner("100\n");
        double cashReceived = billingService.promptForCashReceived(scanner, 50);
        assertEquals(100.0, cashReceived);
    }

    @Test
    void testPromptForCashReceived_invalidInput() {
        Scanner scanner = new Scanner("abc\n100\n");
        double cashReceived = billingService.promptForCashReceived(scanner, 50);
        assertEquals(100.0, cashReceived);
    }

    @Test
    void testPromptForCashReceived_insufficientAmount() {
        Scanner scanner = new Scanner("20\n100\n");
        double cashReceived = billingService.promptForCashReceived(scanner, 50);
        assertEquals(100.0, cashReceived);
    }

    @Test
    void testProcessTransactions() {
        Bill bill = new Bill.BillBuilder().withBillDate(new Date()).build();
        List<Transaction> transactions = new ArrayList<>();

        Transaction transaction = new Transaction();

        Item item = new Item("001", "Milk", 100);
        transaction.addItem(item, 1);

        transactions.add(transaction);

        bill = billingService.processTransactions(bill, transactions);

        assertNotNull(bill);
        assertEquals(1, bill.getTransactions().size());
        verify(shelvesDAO).updateShelfQuantityAndRemoveIfZero("001", 1);
        verify(replenishShelves).replenishShelves("001");
    }
}
