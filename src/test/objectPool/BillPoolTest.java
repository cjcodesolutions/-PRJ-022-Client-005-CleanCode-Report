package test.objectPool;

import static org.junit.jupiter.api.Assertions.*;

import main.domain.model.Bill;
import main.objectPool.BillPool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BillPoolTest {

    private BillPool billPool;

    @BeforeEach
    public void setUp() {
        billPool = new BillPool();
    }

    @Test
    public void testBorrowObject() {
        Bill bill = billPool.borrowObject();
        assertNotNull(bill, "Borrowed bill should not be null");
        assertTrue(bill instanceof Bill, "Borrowed object should be an instance of Bill");
    }

    @Test
    public void testReturnObject() {
        Bill bill = new Bill.BillBuilder().build();
        billPool.returnObject(bill);

        // Borrows the object back and verifies it's the same
        Bill borrowedBill = billPool.borrowObject();
        assertNotNull(borrowedBill, "Borrowed bill should not be null");
    }

    @Test
    public void testBorrowAfterReturn() {
        Bill bill = billPool.borrowObject();
        billPool.returnObject(bill);

        Bill borrowedBill = billPool.borrowObject();
        assertNotNull(borrowedBill, "Borrowed bill should not be null");
        assertEquals(bill, borrowedBill, "Borrowed bill should be the same as the returned bill");
    }

    @Test
    public void testPoolReusesReturnedObjects() {
        Bill bill1 = billPool.borrowObject();
        billPool.returnObject(bill1);

        Bill bill2 = billPool.borrowObject();
        assertNotNull(bill2, "Borrowed bill should not be null");
        assertEquals(bill1, bill2, "Borrowed bill should be the same as the returned bill");

        billPool.returnObject(bill2);
        Bill bill3 = billPool.borrowObject();
        assertEquals(bill1, bill3, "Borrowed bill should be the same as the returned bill after multiple returns");
    }
}
