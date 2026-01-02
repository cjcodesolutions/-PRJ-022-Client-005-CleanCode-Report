package test.domain.model;

import main.domain.model.Item;
import main.domain.model.Transaction;
import main.domain.model.Transaction.TransactionItem;
import main.command.Command;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionTest {

    private Transaction transaction;

    @BeforeEach
    public void setUp() {
        transaction = new Transaction();
    }

    @Test
    public void testAddItem() {
        Item item = new Item("001", "Milk", 50.0);
        transaction.addItem(item, 2);

        List<TransactionItem> items = transaction.getItems();
        assertEquals(1, items.size());
        assertEquals("001", items.get(0).getItem().getCode());
        assertEquals(2, items.get(0).getQuantity());
        assertEquals(100.0, items.get(0).getTotalPrice(), 0.001);
    }

    @Test
    public void testRemoveItem() {
        Item item = new Item("001", "Milk", 50.0);
        transaction.addItem(item, 2);
        transaction.removeItem(item, 1);

        List<TransactionItem> items = transaction.getItems();
        assertEquals(1, items.size());
        assertEquals(1, items.get(0).getQuantity());
        assertEquals(50.0, items.get(0).getTotalPrice(), 0.001);
    }

    @Test
    public void testRemoveItemCompletely() {
        Item item = new Item("001", "Milk", 50.0);
        transaction.addItem(item, 2);
        transaction.removeItem(item, 2);

        List<TransactionItem> items = transaction.getItems();
        assertEquals(0, items.size());
    }

    @Test
    public void testClear() {
        Item item = new Item("001", "Milk", 50.0);
        transaction.addItem(item, 2);
        transaction.setId(1);
        transaction.setBillId(1);
        transaction.setItemId("001");
        transaction.setItemName("Milk");
        transaction.setQuantity(2);
        transaction.setTotalPrice(100.0);

        transaction.clear();

        assertEquals(0, transaction.getId());
        assertEquals(0, transaction.getBillId());
        assertNull(transaction.getItemId());
        assertNull(transaction.getItemName());
        assertEquals(0, transaction.getQuantity());
        assertEquals(0.0, transaction.getTotalPrice(), 0.001);
        assertEquals(0, transaction.getItems().size());
    }

    @Test
    public void testUndoAndRedoCommand() {
        class MockCommand implements Command {
            private boolean executed = false;

            @Override
            public void execute() {
                executed = true;
            }

            @Override
            public void undo() {
                executed = false;
            }

            public boolean isExecuted() {
                return executed;
            }
        }

        MockCommand mockCommand = new MockCommand();

        // Execute command
        transaction.executeCommand(mockCommand);
        assertTrue(mockCommand.isExecuted());

        // Undo command
        transaction.undoLastCommand();
        assertFalse(mockCommand.isExecuted());

        // Redo command
        transaction.redoLastCommand();
        assertTrue(mockCommand.isExecuted());
    }
}
