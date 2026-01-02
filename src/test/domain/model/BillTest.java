package test.domain.model;

import main.domain.model.Bill;
import main.domain.model.Item;
import main.domain.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class BillTest {

    private Bill bill;

    @BeforeEach
    public void setUp() {
        bill = new Bill.BillBuilder()
                .withBillId(1)
                .withTotalAmount(0.0)
                .withCashTendered(0.0)
                .withBillDate(new Date())
                .build();
    }

    @Test
    public void testCalculateFinalAmountWithNoDiscount() {
        Transaction transaction = createTransaction("001", 2, 50.0);
        bill.addTransaction(transaction);

        double finalAmount = bill.calculateFinalAmount();
        assertEquals(100.0, finalAmount, 0.001);
    }

    @Test
    public void testCalculateFinalAmountWithDiscount() {
        Transaction transaction = createTransaction("001", 2, 50.0);
        bill.addTransaction(transaction);

        bill.setDiscountStrategy(amount -> amount * 0.9); // 10% discount

        double finalAmount = bill.calculateFinalAmount();
        assertEquals(90.0, finalAmount, 0.001);
    }

    @Test
    public void testCalculateFinalAmountWithTax() {
        Transaction transaction = createTransaction("001", 2, 50.0);
        bill.addTransaction(transaction);

        bill.setDiscountStrategy(amount -> amount * 0.9); // 10% discount

        double finalAmountWithTax = bill.calculateFinalAmountWithTax();
        assertEquals(94.5, finalAmountWithTax, 0.001); // 5% tax on 90.0
    }

    @Test
    public void testCalculateFinalPriceAndChange() {
        Transaction transaction = createTransaction("001", 2, 50.0);
        bill.addTransaction(transaction);

        bill.setDiscountStrategy(amount -> amount * 0.9); // 10% discount
        bill.setCashTendered(100.0);

        bill.calculateFinalPriceAndChange();

        assertEquals(10.0, bill.getDiscountAmount(), 0.001);
        assertEquals(4.5, bill.getTaxAmount(), 0.001);
        assertEquals(94.5, bill.getFinalPrice(), 0.001);
        assertEquals(5.5, bill.getChangeGiven(), 0.001);
    }

    @Test
    public void testClear() {
        Transaction transaction = createTransaction("001", 2, 50.0);
        bill.addTransaction(transaction);
        bill.setCashTendered(100.0);
        bill.calculateFinalPriceAndChange();

        bill.clear();

        assertEquals(0, bill.getBillId());
        assertEquals(0.0, bill.getTotalAmount(), 0.001);
        assertEquals(0.0, bill.getCashTendered(), 0.001);
        assertEquals(0.0, bill.getChangeGiven(), 0.001);
        assertEquals(0.0, bill.getDiscountAmount(), 0.001);
        assertEquals(0.0, bill.getTaxAmount(), 0.001);
        assertEquals(0.0, bill.getFinalPrice(), 0.001);
        assertTrue(bill.getTransactions().isEmpty());
    }

    private Transaction createTransaction(String itemCode, int quantity, double price) {
        Item item = new Item(itemCode, "Milk", price);
        Transaction transaction = new Transaction();
        transaction.addItem(item, quantity);
        return transaction;
    }
}
