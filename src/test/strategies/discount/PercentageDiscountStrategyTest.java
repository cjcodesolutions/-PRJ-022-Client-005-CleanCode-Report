package test.strategies.discount;

import static org.junit.jupiter.api.Assertions.*;

import main.strategies.discount.PercentageDiscountStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PercentageDiscountStrategyTest {

    private PercentageDiscountStrategy discountStrategy;

    @BeforeEach
    public void setUp() {
        discountStrategy = new PercentageDiscountStrategy(10.0); // 10% discount
    }

    @Test
    public void testApplyDiscount() {
        double totalAmount = 100.0;
        double discountedAmount = discountStrategy.applyDiscount(totalAmount);
        assertEquals(90.0, discountedAmount, 0.01);
    }

    @Test
    public void testApplyDiscount_WithZeroDiscount() {
        discountStrategy = new PercentageDiscountStrategy(0.0);
        double totalAmount = 100.0;
        double discountedAmount = discountStrategy.applyDiscount(totalAmount);
        assertEquals(100.0, discountedAmount, 0.01);
    }

    @Test
    public void testApplyDiscount_WithFullDiscount() {
        discountStrategy = new PercentageDiscountStrategy(100.0);
        double totalAmount = 100.0;
        double discountedAmount = discountStrategy.applyDiscount(totalAmount);
        assertEquals(0.0, discountedAmount, 0.01);
    }

    @Test
    public void testApplyDiscount_WithNegativeDiscount() {
        discountStrategy = new PercentageDiscountStrategy(-10.0);
        double totalAmount = 100.0;
        double discountedAmount = discountStrategy.applyDiscount(totalAmount);
        assertEquals(110.0, discountedAmount, 0.01);
    }
}
