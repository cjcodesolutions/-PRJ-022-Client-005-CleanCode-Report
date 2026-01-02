package test.decorators;

import main.decorators.TaxDecorator;
import main.domain.model.BillComponent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TaxDecoratorTest {

    @Test
    public void testCalculateFinalAmountWith10PercentTax() {
        // Create a base bill with a value of 100.0 using a lambda expression
        BillComponent baseBill = () -> 100.0;
        double taxRate = 10.0;

        TaxDecorator taxDecorator = new TaxDecorator(baseBill, taxRate);

        double finalAmount = taxDecorator.calculateFinalAmount();
        double expectedAmount = 100.0 * 1.10;

        assertEquals(expectedAmount, finalAmount, 0.001, "The final amount should include the 10% tax");
    }

    @Test
    public void testCalculateFinalAmountWith20PercentTax() {
        // Create a base bill with a value of 200.0 using a lambda expression
        BillComponent baseBill = () -> 200.0;
        double taxRate = 20.0;

        TaxDecorator taxDecorator = new TaxDecorator(baseBill, taxRate);

        double finalAmount = taxDecorator.calculateFinalAmount();
        double expectedAmount = 200.0 * 1.20;

        assertEquals(expectedAmount, finalAmount, 0.001, "The final amount should include the 20% tax");
    }

    @Test
    public void testCalculateFinalAmountWithZeroTax() {
        // Create a base bill with a value of 150.0 using a lambda expression   
        BillComponent baseBill = () -> 150.0;
        double taxRate = 0.0;
        
        TaxDecorator taxDecorator = new TaxDecorator(baseBill, taxRate);

        double finalAmount = taxDecorator.calculateFinalAmount();
        double expectedAmount = 150.0;

        assertEquals(expectedAmount, finalAmount, 0.001, "The final amount should be the same as the base amount with 0% tax");
    }
}
