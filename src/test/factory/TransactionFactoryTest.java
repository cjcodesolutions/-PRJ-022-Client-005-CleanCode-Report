package test.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import main.domain.model.Transaction;
import main.factory.TransactionFactory;
import main.objectPool.TransactionPool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class TransactionFactoryTest {

    @Mock
    private TransactionPool transactionPool;

    private TransactionFactory transactionFactory;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        transactionFactory = new TransactionFactory(transactionPool);
    }

    @Test
    public void testCreateTransaction() {
        // Arrange: Create a mock Transaction object
        Transaction mockTransaction = mock(Transaction.class);
        when(transactionPool.borrowObject()).thenReturn(mockTransaction);

        Transaction transaction = transactionFactory.createTransaction();

        assertNotNull(transaction, "Transaction should not be null");
        assertEquals(mockTransaction, transaction, "The created transaction should be the mock transaction");
        verify(transactionPool, times(1)).borrowObject();
    }

    @Test
    public void testReleaseTransaction() {
        // Arrange: Create a mock Transaction object
        Transaction mockTransaction = mock(Transaction.class);

        transactionFactory.releaseTransaction(mockTransaction);

        verify(transactionPool, times(1)).returnObject(mockTransaction);
    }
}
