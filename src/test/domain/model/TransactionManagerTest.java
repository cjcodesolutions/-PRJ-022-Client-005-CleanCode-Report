package test.domain.model;

import main.domain.model.Transaction;
import main.domain.model.TransactionBuilder;
import main.domain.model.TransactionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TransactionManagerTest {

    private TransactionManager transactionManager;

    @BeforeEach
    public void setUp() {
        transactionManager = new TransactionManager();
    }

    @Test
    public void testAddTransaction() {
        Transaction transaction = new TransactionBuilder()
                .setId(1)
                .setBillId(100)
                .setItemId("1")
                .setItemName("Milk")
                .setQuantity(2)
                .setTotalPrice(50.0)
                .build();

        transactionManager.addTransaction(transaction);
        List<Transaction> transactions = transactionManager.getTransactions();
        assertEquals(1, transactions.size());
        assertEquals(transaction, transactions.get(0));
    }

    @Test
    public void testRemoveTransaction() {
        Transaction transaction = new TransactionBuilder()
                .setId(1)
                .setBillId(100)
                .setItemId("1")
                .setItemName("Milk")
                .setQuantity(2)
                .setTotalPrice(50.0)
                .build();

        transactionManager.addTransaction(transaction);
        transactionManager.removeTransaction(transaction);
        List<Transaction> transactions = transactionManager.getTransactions();
        assertTrue(transactions.isEmpty());
    }

    @Test
    public void testClearTransactions() {
        Transaction transaction1 = new TransactionBuilder()
                .setId(1)
                .setBillId(100)
                .setItemId("1")
                .setItemName("Milk")
                .setQuantity(2)
                .setTotalPrice(50.0)
                .build();

        Transaction transaction2 = new TransactionBuilder()
                .setId(2)
                .setBillId(101)
                .setItemId("2")
                .setItemName("Bread")
                .setQuantity(3)
                .setTotalPrice(75.0)
                .build();

        transactionManager.addTransaction(transaction1);
        transactionManager.addTransaction(transaction2);
        transactionManager.clear();
        List<Transaction> transactions = transactionManager.getTransactions();
        assertTrue(transactions.isEmpty());
    }

    @Test
    public void testGetTransactions() {
        Transaction transaction1 = new TransactionBuilder()
                .setId(1)
                .setBillId(100)
                .setItemId("1")
                .setItemName("Milk")
                .setQuantity(2)
                .setTotalPrice(50.0)
                .build();

        Transaction transaction2 = new TransactionBuilder()
                .setId(2)
                .setBillId(101)
                .setItemId("2")
                .setItemName("Bread")
                .setQuantity(3)
                .setTotalPrice(75.0)
                .build();

        transactionManager.addTransaction(transaction1);
        transactionManager.addTransaction(transaction2);
        List<Transaction> transactions = transactionManager.getTransactions();
        assertEquals(2, transactions.size());
        assertTrue(transactions.contains(transaction1));
        assertTrue(transactions.contains(transaction2));
    }
}
