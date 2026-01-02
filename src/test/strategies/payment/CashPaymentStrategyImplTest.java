package test.strategies.payment;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.strategies.payment.CashPaymentStrategyImpl;

public class CashPaymentStrategyImplTest {

    private CashPaymentStrategyImpl paymentStrategy;

    @BeforeEach
    public void setUp() {
        // Initialize with a cash amount
        paymentStrategy = new CashPaymentStrategyImpl(100.0);
    }

    @Test
    public void testPay() {
        // Redirect System.out to capture print statements
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        paymentStrategy.pay(75.0);

        // Verify the output
        String expectedOutput = "Cash received: 100.00\n" +
                "Total Amount: 75.00\n" +
                "Change to give back: 25.00\n";
        String actualOutput = outContent.toString();

        String[] expectedLines = expectedOutput.split("\\n");
        String[] actualLines = actualOutput.split("\\n");

        // Trim each line before comparison
        for (int i = 0; i < expectedLines.length; i++) {
            expectedLines[i] = expectedLines[i].trim();
            actualLines[i] = actualLines[i].trim();
        }
        assertArrayEquals(expectedLines, actualLines);
    }
}
