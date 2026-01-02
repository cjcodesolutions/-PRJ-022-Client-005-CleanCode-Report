package test.command;

import main.command.AddItemCommand;
import main.domain.model.Item;
import main.domain.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AddItemCommandTest {

    private Transaction transaction;
    private Item item;
    private AddItemCommand addItemCommand;
    private final int itemQuantity = 5;

    @BeforeEach
    public void setUp() {
        transaction = new Transaction();
        item = new Item("001", "Milk", 10.0);
        addItemCommand = new AddItemCommand(transaction, item, itemQuantity);
    }

    @Test
    public void testExecute() {
        // Testing Execute method by adding an item to the transaction and checking if the item is added to the transaction
        addItemCommand.execute();
        assertEquals(1, transaction.getItems().size());
        Transaction.TransactionItem transactionItem = transaction.getItems().get(0);
        assertEquals(item, transactionItem.getItem());
        assertEquals(itemQuantity, transactionItem.getQuantity());
    }

    @Test
    public void testUndo() {
        // Testing Undo method by adding an item to the transaction, then undoing the action and checking if the item is removed from the transaction
        addItemCommand.execute();
        addItemCommand.undo();
        assertEquals(0, transaction.getItems().size());
    }
}
