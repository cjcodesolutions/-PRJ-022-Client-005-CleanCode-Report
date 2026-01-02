package test.scheduler;

import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


import main.domain.dao.ShelvesDAO;
import main.domain.dao.StockDAO;
import main.domain.model.ItemStock;
import main.domain.model.Shelf;
import main.scheduler.ExpirationCheckTask;
import main.scheduler.ReplenishShelves;

public class ExpirationCheckTaskTest {

    @Mock
    private StockDAO stockDAO;

    @Mock
    private ShelvesDAO shelvesDAO;

    @Mock
    private ReplenishShelves replenishShelves;

    @InjectMocks
    private ExpirationCheckTask expirationCheckTask;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testRun() {
        List<ItemStock> expiredStocks = Arrays.asList(mock(ItemStock.class));
        List<Shelf> expiredShelves = Arrays.asList(mock(Shelf.class));

        when(stockDAO.findExpiredStock()).thenReturn(expiredStocks);
        doNothing().when(stockDAO).removeExpiredStock(expiredStocks);

        when(shelvesDAO.findExpiredShelves()).thenReturn(expiredShelves);
        doNothing().when(shelvesDAO).removeExpiredShelves(expiredShelves);

        expirationCheckTask.run();

        verify(stockDAO).findExpiredStock();
        verify(stockDAO).removeExpiredStock(expiredStocks);

        verify(shelvesDAO).findExpiredShelves();
        verify(shelvesDAO).removeExpiredShelves(expiredShelves);
    }
}
