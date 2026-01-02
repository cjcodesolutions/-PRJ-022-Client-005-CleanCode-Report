package test.scheduler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.sql.Date;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import main.domain.dao.ShelvesDAO;
import main.domain.dao.StockDAO;
import main.domain.model.ItemStock;
import main.domain.model.Shelf;
import main.scheduler.ReplenishShelvesImpl;
import main.scheduler.ReshelvingEventLogger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class ReplenishShelvesImplTest {

    @Mock
    private StockDAO stockDAO;

    @Mock
    private ShelvesDAO shelvesDAO;

    @Mock
    private ReshelvingEventLogger reshelvingEventLogger;

    private ReplenishShelvesImpl replenishShelvesImpl;

    private final int MIN_QTY = 5;
    private final int MAX_CAPACITY = 25;
    private final int END_OF_DAY_QTY = 25;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        replenishShelvesImpl = new ReplenishShelvesImpl(stockDAO, shelvesDAO, reshelvingEventLogger, MIN_QTY,
                MAX_CAPACITY, END_OF_DAY_QTY);
    }

    @Test
    public void testReplenishShelves() {
        String itemCode = "001";

        Shelf shelf1 = new Shelf(itemCode, 2, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 100000));
        Shelf shelf2 = new Shelf(itemCode, 2, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 200000));
        List<Shelf> shelves = Arrays.asList(shelf1, shelf2);

        ItemStock stock1 = new ItemStock(1, itemCode, "Milk", 50, new Date(System.currentTimeMillis() - 100000),
                new Date(System.currentTimeMillis() + 300000));
        ItemStock stock2 = new ItemStock(2, itemCode, "Bread", 20, new Date(System.currentTimeMillis() - 200000),
                new Date(System.currentTimeMillis() + 400000));
        List<ItemStock> stocks = Arrays.asList(stock1, stock2);

        Shelf existingShelf = new Shelf(itemCode, 5, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 300000));

        when(shelvesDAO.findShelvesByItemCode(itemCode)).thenReturn(shelves);
        when(stockDAO.findStockByItemCode(itemCode)).thenReturn(stocks);
        when(shelvesDAO.findShelfByItemCodeAndExpiryDate(itemCode, stock1.getStockExpiryDate()))
                .thenReturn(existingShelf);

        replenishShelvesImpl.replenishShelves(itemCode);

        verify(shelvesDAO, times(1)).findShelvesByItemCode(itemCode);
        verify(stockDAO, times(1)).findStockByItemCode(itemCode);
        verify(shelvesDAO, times(1)).updateShelf(any(Shelf.class));
        verify(stockDAO, times(1)).updateStockQuantity(any(Integer.class), any(Integer.class));
        verify(reshelvingEventLogger, times(1)).logReshelvingEvent(any(String.class), any(Integer.class));
    }

    @Test
    public void testEndOfDayReplenishment() {
        String itemCode1 = "001";
        String itemCode2 = "002";

        List<String> itemCodes = Arrays.asList(itemCode1, itemCode2);

        Date expiryDate1 = new Date(System.currentTimeMillis() + 300000);
        Date expiryDate2 = new Date(System.currentTimeMillis() + 400000);

        Shelf shelf1 = new Shelf(itemCode1, 0, new Date(System.currentTimeMillis()), expiryDate1);
        List<Shelf> shelves1 = Arrays.asList(shelf1);

        Shelf shelf2 = new Shelf(itemCode2, 0, new Date(System.currentTimeMillis()), expiryDate2);
        List<Shelf> shelves2 = Arrays.asList(shelf2);

        ItemStock stock1 = new ItemStock(1, itemCode1, "Milk", 50, new Date(System.currentTimeMillis() - 100000),
                expiryDate1);
        ItemStock stock2 = new ItemStock(2, itemCode2, "Bread", 20, new Date(System.currentTimeMillis() - 200000),
                expiryDate2);

        when(shelvesDAO.getAllItemCodes()).thenReturn(itemCodes);
        when(shelvesDAO.findShelvesByItemCode(itemCode1)).thenReturn(shelves1);
        when(shelvesDAO.findShelvesByItemCode(itemCode2)).thenReturn(shelves2);
        when(stockDAO.findStockByItemCode(itemCode1)).thenReturn(Arrays.asList(stock1));
        when(stockDAO.findStockByItemCode(itemCode2)).thenReturn(Arrays.asList(stock2));
        when(shelvesDAO.findShelfByItemCodeAndExpiryDate(itemCode1, expiryDate1)).thenReturn(shelf1);
        when(shelvesDAO.findShelfByItemCodeAndExpiryDate(itemCode2, expiryDate2)).thenReturn(shelf2);

        replenishShelvesImpl.endOfDayReplenishment();

        verify(shelvesDAO, times(1)).getAllItemCodes();
        verify(shelvesDAO, times(2)).findShelvesByItemCode(any(String.class));
        verify(shelvesDAO, times(2)).updateShelf(any(Shelf.class));
        verify(stockDAO, times(2)).updateStockQuantity(any(Integer.class), any(Integer.class));
        verify(reshelvingEventLogger, times(4)).logReshelvingEvent(any(String.class), any(Integer.class));
    }

    @Test
    public void testReplenishShelves_EmptyShelves() {
        String itemCode = "001";
        List<Shelf> shelves = Collections.emptyList();
        List<ItemStock> stocks = Arrays.asList(new ItemStock(1, itemCode, "Milk", 50,
                new Date(System.currentTimeMillis() - 100000), new Date(System.currentTimeMillis() + 300000)));

        when(shelvesDAO.findShelvesByItemCode(itemCode)).thenReturn(shelves);
        when(stockDAO.findStockByItemCode(itemCode)).thenReturn(stocks);

        replenishShelvesImpl.replenishShelves(itemCode);

        verify(shelvesDAO, times(1)).findShelvesByItemCode(itemCode);
        verify(stockDAO, times(1)).findStockByItemCode(itemCode);
        verify(shelvesDAO, times(0)).updateShelf(any(Shelf.class));
        verify(stockDAO, times(1)).updateStockQuantity(any(Integer.class), any(Integer.class));
        verify(reshelvingEventLogger, times(1)).logReshelvingEvent(any(String.class), any(Integer.class));
    }

    @Test
    public void testReplenishShelves_EmptyStocks() {
        String itemCode = "001";
        List<Shelf> shelves = Arrays.asList(new Shelf(itemCode, 2, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 100000)));
        List<ItemStock> stocks = Collections.emptyList();

        when(shelvesDAO.findShelvesByItemCode(itemCode)).thenReturn(shelves);
        when(stockDAO.findStockByItemCode(itemCode)).thenReturn(stocks);

        replenishShelvesImpl.replenishShelves(itemCode);

        verify(shelvesDAO, times(1)).findShelvesByItemCode(itemCode);
        verify(stockDAO, times(1)).findStockByItemCode(itemCode);
        verify(shelvesDAO, times(0)).updateShelf(any(Shelf.class));
        verify(stockDAO, times(0)).updateStockQuantity(any(Integer.class), any(Integer.class));
        verify(reshelvingEventLogger, times(0)).logReshelvingEvent(any(String.class), any(Integer.class));
    }

    @Test
    public void testReplenishShelves_ShelfAtMaxCapacity() {
        String itemCode = "001";
        Shelf shelf = new Shelf(itemCode, MAX_CAPACITY, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 100000));
        List<Shelf> shelves = Arrays.asList(shelf);
        List<ItemStock> stocks = Arrays.asList(new ItemStock(1, itemCode, "Milk", 50,
                new Date(System.currentTimeMillis() - 100000), new Date(System.currentTimeMillis() + 300000)));

        when(shelvesDAO.findShelvesByItemCode(itemCode)).thenReturn(shelves);
        when(stockDAO.findStockByItemCode(itemCode)).thenReturn(stocks);

        replenishShelvesImpl.replenishShelves(itemCode);

        verify(shelvesDAO, times(1)).findShelvesByItemCode(itemCode);
        verify(stockDAO, times(0)).findStockByItemCode(itemCode);
        verify(shelvesDAO, times(0)).updateShelf(any(Shelf.class));
        verify(stockDAO, times(0)).updateStockQuantity(any(Integer.class), any(Integer.class));
        verify(reshelvingEventLogger, times(0)).logReshelvingEvent(any(String.class), any(Integer.class));
    }

    @Test
    public void testReplenishShelves_NoMatchingExpiryDateShelf() {
        String itemCode = "001";
        List<Shelf> shelves = Arrays.asList(new Shelf(itemCode, 2, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 100000)));
        ItemStock stock = new ItemStock(1, itemCode, "Milk", 50,
                new Date(System.currentTimeMillis() - 100000), new Date(System.currentTimeMillis() + 300000));

        when(shelvesDAO.findShelvesByItemCode(itemCode)).thenReturn(shelves);
        when(stockDAO.findStockByItemCode(itemCode)).thenReturn(Arrays.asList(stock));
        when(shelvesDAO.findShelfByItemCodeAndExpiryDate(itemCode, stock.getStockExpiryDate())).thenReturn(null);

        replenishShelvesImpl.replenishShelves(itemCode);

        verify(shelvesDAO, times(1)).findShelvesByItemCode(itemCode);
        verify(stockDAO, times(1)).findStockByItemCode(itemCode);
        verify(shelvesDAO, times(1)).addShelf(any(Shelf.class));
        verify(stockDAO, times(1)).updateStockQuantity(any(Integer.class), any(Integer.class));
        verify(reshelvingEventLogger, times(1)).logReshelvingEvent(any(String.class), any(Integer.class));
    }

    @Test
    public void testReplenishShelves_NegativeStockQuantity() {
        String itemCode = "001";
        Shelf shelf = new Shelf(itemCode, 2, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 100000));
        List<Shelf> shelves = Arrays.asList(shelf);
        ItemStock stock = new ItemStock(1, itemCode, "Milk", -10,
                new Date(System.currentTimeMillis() - 100000), new Date(System.currentTimeMillis() + 300000));
    
        when(shelvesDAO.findShelvesByItemCode(itemCode)).thenReturn(shelves);
        when(stockDAO.findStockByItemCode(itemCode)).thenReturn(Arrays.asList(stock));
    
        replenishShelvesImpl.replenishShelves(itemCode);
    
        verify(shelvesDAO, times(1)).findShelvesByItemCode(itemCode);
        verify(stockDAO, times(1)).findStockByItemCode(itemCode);
        verify(shelvesDAO, times(0)).updateShelf(any(Shelf.class));
    }
}
