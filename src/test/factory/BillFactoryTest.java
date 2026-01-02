package test.factory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;


import main.domain.model.Bill;
import main.factory.BillFactory;
import main.objectPool.BillPool;

public class BillFactoryTest {

    @Mock
    private BillPool billPool;

    private BillFactory billFactory;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        billFactory = new BillFactory(billPool);
    }

    @Test
    public void testCreateBill() {
        // Arrange: Create a mock Bill object
        Bill mockBill = mock(Bill.class);

        when(billPool.borrowObject()).thenReturn(mockBill);

        Bill bill = billFactory.createBill();

        assertNotNull(bill, "Bill should not be null");
        assertEquals(mockBill, bill, "The created bill should be the mock bill");
        verify(billPool, times(1)).borrowObject();
    }

    @Test
    public void testReleaseBill() {
        // Arrange: Create a mock Bill object
        Bill mockBill = mock(Bill.class);
        
        billFactory.releaseBill(mockBill);

        verify(billPool, times(1)).returnObject(mockBill);
    }
}
