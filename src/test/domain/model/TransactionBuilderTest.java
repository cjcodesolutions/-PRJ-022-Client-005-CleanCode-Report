package test.domain.model;

import main.domain.model.Transaction;
import main.domain.model.TransactionBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TransactionBuilderTest {

    @Test
    public void testTransactionBuilder() {
        int id = 1;
        int billId = 2;
        String itemId = "1";
        String itemName = "Milk";
        int quantity = 5;
        double totalPrice = 100.0;

        Transaction transaction = new TransactionBuilder()
                .setId(id)
                .setBillId(billId)
                .setItemId(itemId)
                .setItemName(itemName)
                .setQuantity(quantity)
                .setTotalPrice(totalPrice)
                .build();

        assertEquals(id, transaction.getId());
        assertEquals(billId, transaction.getBillId());
        assertEquals(itemId, transaction.getItemId());
        assertEquals(itemName, transaction.getItemName());
        assertEquals(quantity, transaction.getQuantity());
        assertEquals(totalPrice, transaction.getTotalPrice(), 0.001);
    }
}
