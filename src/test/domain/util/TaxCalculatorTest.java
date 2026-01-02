package test.domain.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.domain.util.TaxCalculator;

class TaxCalculatorTest {

    private TaxCalculator taxCalculator;

    @BeforeEach
    public void setUp() {
        double taxRate = 10.0; // Example tax rate
        taxCalculator = new TaxCalculator(taxRate);
    }

    @Test
    public void testCalculateTax() {
        double amount = 100.0;
        double expectedTaxedAmount = 110.0; // 100 + 10% of 100
        double actualTaxedAmount = taxCalculator.calculateTax(amount);
        assertEquals(expectedTaxedAmount, actualTaxedAmount, 0.0001);
    }

    @Test
    public void testCalculateTax_ZeroAmount() {
        double amount = 0.0;
        double expectedTaxedAmount = 0.0;
        double actualTaxedAmount = taxCalculator.calculateTax(amount);
        assertEquals(expectedTaxedAmount, actualTaxedAmount, 0.0001);
    }

    @Test
    public void testCalculateTax_NegativeAmount() {
        double amount = -100.0;
        double expectedTaxedAmount = -110.0; // -100 + 10% of -100
        double actualTaxedAmount = taxCalculator.calculateTax(amount);
        assertEquals(expectedTaxedAmount, actualTaxedAmount, 0.0001);
    }

    @Test
    public void testCalculateTax_SmallTaxRate() {
        taxCalculator = new TaxCalculator(1.0); // Setting a small tax rate
        double amount = 100.0;
        double expectedTaxedAmount = 101.0; // 100 + 1% of 100
        double actualTaxedAmount = taxCalculator.calculateTax(amount);
        assertEquals(expectedTaxedAmount, actualTaxedAmount, 0.0001);
    }

    @Test
    public void testCalculateTax_LargeTaxRate() {
        taxCalculator = new TaxCalculator(100.0); // Setting a large tax rate
        double amount = 100.0;
        double expectedTaxedAmount = 200.0; // 100 + 100% of 100
        double actualTaxedAmount = taxCalculator.calculateTax(amount);
        assertEquals(expectedTaxedAmount, actualTaxedAmount, 0.0001);
    }
}
