package test.domain.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import main.domain.model.Bill;
import main.domain.model.Item;
import main.domain.model.Transaction;
import main.domain.util.BillFormatter;

public class BillFormatterTest {

    @Mock
    private Bill bill;
    @Mock
    private Transaction transaction;
    @Mock
    private Transaction.TransactionItem transactionItem;
    @Mock
    private Item item;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testFormat() {
        // Setting up the mock behaviors
        when(bill.getBillId()).thenReturn(123);
        when(bill.getBillDate()).thenReturn(new Date());
        when(bill.getTransactions()).thenReturn(Arrays.asList(transaction));
        when(transaction.getItemQuantities()).thenReturn(Arrays.asList(transactionItem));
        when(transactionItem.getItem()).thenReturn(item);
        when(item.getName()).thenReturn("Milk");
        when(transactionItem.getQuantity()).thenReturn(2);
        when(item.getPrice()).thenReturn(10.0);
        when(transactionItem.getTotalPrice()).thenReturn(20.0);
        when(bill.calculateFinalAmount()).thenReturn(90.0);
        when(bill.getTotalAmount()).thenReturn(100.0);
        when(bill.getDiscountAmount()).thenReturn(10.0);
        when(bill.getTaxAmount()).thenReturn(5.0);
        when(bill.getFinalPrice()).thenReturn(95.0);
        when(bill.getCashTendered()).thenReturn(100.0);
        when(bill.getChangeGiven()).thenReturn(5.0);

        // Formatting the bill
        String formattedBill = BillFormatter.format(bill);

        // Preparing expected values
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String expectedDate = dateFormat.format(bill.getBillDate());

        // Constructing the expected formatted bill string
        StringBuilder expectedBillDetails = new StringBuilder();
        expectedBillDetails.append("Bill ID: 123\n")
                .append("Date: ").append(expectedDate).append("\n\n")
                .append(String.format("%-15s %-10s %-12s %-12s\n", "Item Name", "Quantity", "Item Price", "Total Price"))
                .append("---------------------------------------------------\n")
                .append(String.format("%-16s %-10d %-11.2f %-11.2f\n", "Milk", 2, 10.0, 20.0))
                .append("\n")
                .append(String.format("%-39s %-15.2f\n", "Full Price:", 100.0))
                .append(String.format("%-39s %-15.2f\n", "Discount:", 10.0))
                .append(String.format("%-39s %-15.2f\n", "Discounted Price:", 90.0))
                .append(String.format("%-39s %-15.2f\n", "Tax:", 5.0))
                .append(String.format("%-39s %-15.2f\n", "Final Price:", 95.0))
                .append(String.format("%-39s %-15.2f\n", "Cash Tendered:", 100.0))
                .append(String.format("%-39s %-15.2f\n", "Change Given:", 5.0));

        // Asserting the formatted bill
        assertEquals(expectedBillDetails.toString(), formattedBill);
    }
}
