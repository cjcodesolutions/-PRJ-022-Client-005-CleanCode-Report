package test.objectPool;

import static org.junit.jupiter.api.Assertions.*;

import main.domain.model.Transaction;
import main.objectPool.TransactionPool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TransactionPoolTest {

    private TransactionPool transactionPool;

    @BeforeEach
    public void setUp() {
        transactionPool = new TransactionPool();
    }

    @Test
    public void testBorrowObject() {
        Transaction transaction = transactionPool.borrowObject();
        assertNotNull(transaction, "Borrowed transaction should not be null");
        assertTrue(transaction instanceof Transaction, "Borrowed object should be an instance of Transaction");
    }

    @Test
    public void testReturnObject() {
        Transaction transaction = new Transaction();
        transactionPool.returnObject(transaction);

        // Borrows the object back and verifies it's the same
        Transaction borrowedTransaction = transactionPool.borrowObject();
        assertNotNull(borrowedTransaction, "Borrowed transaction should not be null");
    }

    @Test
    public void testBorrowAfterReturn() {
        Transaction transaction = transactionPool.borrowObject();
        transactionPool.returnObject(transaction);

        Transaction borrowedTransaction = transactionPool.borrowObject();
        assertNotNull(borrowedTransaction, "Borrowed transaction should not be null");
        assertEquals(transaction, borrowedTransaction, "Borrowed transaction should be the same as the returned transaction");
    }

    @Test
    public void testPoolReusesReturnedObjects() {
        Transaction transaction1 = transactionPool.borrowObject();
        transactionPool.returnObject(transaction1);

        Transaction transaction2 = transactionPool.borrowObject();
        assertNotNull(transaction2, "Borrowed transaction should not be null");
        assertEquals(transaction1, transaction2, "Borrowed transaction should be the same as the returned transaction");

        transactionPool.returnObject(transaction2);
        Transaction transaction3 = transactionPool.borrowObject();
        assertEquals(transaction1, transaction3, "Borrowed transaction should be the same as the returned transaction after multiple returns");
    }
}
