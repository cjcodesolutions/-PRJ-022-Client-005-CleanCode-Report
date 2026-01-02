package test.observer;

import static org.mockito.Mockito.*;

import main.scheduler.ReplenishShelves;
import main.observer.StockReplenishmentObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class StockReplenishmentObserverTest {

    @Mock
    private ReplenishShelves replenishShelves;

    private StockReplenishmentObserver stockReplenishmentObserver;

    private final int LOW_STOCK_THRESHOLD = 5;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        stockReplenishmentObserver = new StockReplenishmentObserver(replenishShelves, LOW_STOCK_THRESHOLD);
    }

    @Test
    public void testUpdate_WhenBelowLOW_STOCK_THRESHOLD() {
        String itemCode = "001";
        int newQuantity = 4; // Below the LOW_STOCK_THRESHOLD

        stockReplenishmentObserver.update(itemCode, newQuantity);

        // Verify that replenishShelves was called with the correct item code
        verify(replenishShelves, times(1)).replenishShelves(itemCode);
    }

    @Test
    public void testUpdate_WhenAboveLOW_STOCK_THRESHOLD() {
        String itemCode = "001";
        int newQuantity = 15; // Above the LOW_STOCK_THRESHOLD

        stockReplenishmentObserver.update(itemCode, newQuantity);

        // Verify that replenishShelves was not called
        verify(replenishShelves, never()).replenishShelves(itemCode);
    }

    @Test
    public void testUpdate_WhenAtLOW_STOCK_THRESHOLD() {
        String itemCode = "001";
        int newQuantity = LOW_STOCK_THRESHOLD; // Exactly at the LOW_STOCK_THRESHOLD

        stockReplenishmentObserver.update(itemCode, newQuantity);

        // Verify that replenishShelves was not called
        verify(replenishShelves, never()).replenishShelves(itemCode);
    }
}
