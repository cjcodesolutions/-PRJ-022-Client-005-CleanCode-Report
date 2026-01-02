package test.domain.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import main.domain.util.DiscountCalculator;
import main.strategies.discount.DiscountStrategy;

class DiscountCalculatorTest {

    @Mock
    private DiscountStrategy discountStrategy;

    private DiscountCalculator discountCalculator;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        discountCalculator = new DiscountCalculator(discountStrategy);
    }

    @Test
    public void testApplyDiscount() {
        double totalAmount = 100.0;
        when(discountStrategy.applyDiscount(totalAmount)).thenReturn(90.0);

        double discountedAmount = discountCalculator.applyDiscount(totalAmount);
        assertEquals(90.0, discountedAmount);

        verify(discountStrategy).applyDiscount(totalAmount);
    }

    @Test
    public void testSetDiscountStrategy() {
        DiscountStrategy newDiscountStrategy = mock(DiscountStrategy.class);
        when(newDiscountStrategy.applyDiscount(100.0)).thenReturn(80.0);

        discountCalculator.setDiscountStrategy(newDiscountStrategy);

        double totalAmount = 100.0;
        double discountedAmount = discountCalculator.applyDiscount(totalAmount);
        assertEquals(80.0, discountedAmount);

        verify(newDiscountStrategy).applyDiscount(totalAmount);
    }

    @Test
    public void testGetDiscountStrategy() {
        DiscountStrategy currentStrategy = discountCalculator.getDiscountStrategy();
        assertEquals(discountStrategy, currentStrategy);
    }

    @Test
    public void testApplyDiscount_ZeroTotalAmount() {
        double totalAmount = 0.0;
        when(discountStrategy.applyDiscount(totalAmount)).thenReturn(0.0);

        double discountedAmount = discountCalculator.applyDiscount(totalAmount);
        assertEquals(0.0, discountedAmount);

        verify(discountStrategy).applyDiscount(totalAmount);
    }

    @Test
    public void testApplyDiscount_NegativeTotalAmount() {
        double totalAmount = -50.0;
        when(discountStrategy.applyDiscount(totalAmount)).thenReturn(-50.0);

        double discountedAmount = discountCalculator.applyDiscount(totalAmount);
        assertEquals(-50.0, discountedAmount);

        verify(discountStrategy).applyDiscount(totalAmount);
    }

    @Test
    public void testApplyDiscount_LargeTotalAmount() {
        double totalAmount = 1_000_000.0;
        when(discountStrategy.applyDiscount(totalAmount)).thenReturn(900_000.0);

        double discountedAmount = discountCalculator.applyDiscount(totalAmount);
        assertEquals(900_000.0, discountedAmount);

        verify(discountStrategy).applyDiscount(totalAmount);
    }
}
