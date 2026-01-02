package test.command;

import main.command.RemoveItemCommand;
import main.domain.model.Item;
import main.domain.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RemoveItemCommandTest {

    private Transaction transaction;
    private Item item;
    private RemoveItemCommand removeItemCommand;
    private final int itemQuantity = 5;

    @BeforeEach
    public void setUp() {
        transaction = new Transaction();
        item = new Item("item001", "Test Item", 10.0);
        transaction.addItem(item, itemQuantity); // Add initial item to transaction
        removeItemCommand = new RemoveItemCommand(transaction, item, itemQuantity);
    }

    @Test
    public void testExecute() {
        removeItemCommand.execute();
        assertEquals(0, transaction.getItems().size());
    }

    @Test
    public void testUndo() {
        removeItemCommand.execute();
        removeItemCommand.undo();
        assertEquals(1, transaction.getItems().size());
        Transaction.TransactionItem transactionItem = transaction.getItems().get(0);
        assertEquals(item, transactionItem.getItem());
        assertEquals(itemQuantity, transactionItem.getQuantity());
    }
}
