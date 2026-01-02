package test.domain.dao;

import main.domain.dao.StockDAOImpl;
import main.domain.model.ItemStock;
import main.observer.Observer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class StockDAOImplTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    @Mock
    private Observer observer;

    @InjectMocks
    private StockDAOImpl stockDAO;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
    }

    @Test
    void testAddObserver() {
        stockDAO.addObserver(observer);
        stockDAO.notifyObservers("001", 10);
        verify(observer).update("001", 10);
    }

    @Test
    void testRemoveObserver() {
        stockDAO.addObserver(observer);
        stockDAO.removeObserver(observer);
        stockDAO.notifyObservers("001", 10);
        verify(observer, never()).update("001", 10);
    }

    @Test
    void testNotifyObservers() {
        stockDAO.addObserver(observer);
        stockDAO.notifyObservers("001", 10);
        verify(observer).update("001", 10);
    }

    @Test
    void testFindStockByItemCode() throws SQLException {
        String itemCode = "001";
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getInt("ItemStockID")).thenReturn(1);
        when(resultSet.getString("ItemCode")).thenReturn(itemCode);
        when(resultSet.getString("item_name")).thenReturn("Milk");
        when(resultSet.getInt("Quantity")).thenReturn(10);
        when(resultSet.getDate("DateOfPurchase")).thenReturn(Date.valueOf("2023-01-01"));
        when(resultSet.getDate("ExpiryDate")).thenReturn(Date.valueOf("2023-12-31"));

        List<ItemStock> stocks = stockDAO.findStockByItemCode(itemCode);

        verify(statement).setString(1, itemCode);
        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertEquals(1, stocks.size());
        assertEquals(1, stocks.get(0).getItemStockID());
        assertEquals(itemCode, stocks.get(0).getCode());
        assertEquals("Milk", stocks.get(0).getName());
        assertEquals(10, stocks.get(0).getQuantity());
        assertEquals(Date.valueOf("2023-01-01"), stocks.get(0).getStockDateOfPurchase());
        assertEquals(Date.valueOf("2023-12-31"), stocks.get(0).getStockExpiryDate());
    }

    @Test
    void testUpdateStockQuantity() throws SQLException {
        int itemStockID = 1;
        int newQuantity = 20;
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("ItemCode")).thenReturn("001");

        stockDAO.addObserver(observer);
        stockDAO.updateStockQuantity(itemStockID, newQuantity);

        verify(connection).setAutoCommit(false);
        verify(statement).setInt(1, newQuantity);
        verify(statement).setInt(2, itemStockID);
        verify(statement).executeUpdate();
        verify(statement).setInt(1, itemStockID);
        verify(statement).executeQuery();
        verify(observer).update("001", newQuantity);
        verify(connection).commit();
        verify(connection).setAutoCommit(true);
    }

    @Test
    void testGetAvailableQuantity() throws SQLException {
        String itemCode = "001";
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("TotalQuantity")).thenReturn(100);

        int quantity = stockDAO.getTotalAvailableQuantity(itemCode);

        verify(statement, times(2)).setString(anyInt(), eq(itemCode));
        verify(statement).executeQuery();
        verify(resultSet).next();

        assertEquals(100, quantity);
    }

    @Test
    void testFindStockBelowReorderLevel() throws SQLException {
        int reorderLevel = 50;
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getString("ItemCode")).thenReturn("001");
        when(resultSet.getString("item_name")).thenReturn("Milk");
        when(resultSet.getInt("TotalQuantity")).thenReturn(30);

        List<ItemStock> stocks = stockDAO.findStockBelowReorderLevel(reorderLevel);

        verify(statement).setString(1, String.valueOf(reorderLevel));
        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertEquals(1, stocks.size());
        assertEquals("001", stocks.get(0).getCode());
        assertEquals("Milk", stocks.get(0).getName());
        assertEquals(30, stocks.get(0).getQuantity());
    }

    @Test
    void testFindAllStockDetails() throws SQLException {
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getInt("ItemStockID")).thenReturn(1);
        when(resultSet.getString("ItemCode")).thenReturn("001");
        when(resultSet.getString("item_name")).thenReturn("Milk");
        when(resultSet.getInt("Quantity")).thenReturn(10);
        when(resultSet.getDate("DateOfPurchase")).thenReturn(Date.valueOf("2023-01-01"));
        when(resultSet.getDate("ExpiryDate")).thenReturn(Date.valueOf("2023-12-31"));

        List<ItemStock> stocks = stockDAO.findAllStockDetails();

        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertEquals(1, stocks.size());
        assertEquals(1, stocks.get(0).getItemStockID());
        assertEquals("001", stocks.get(0).getCode());
        assertEquals("Milk", stocks.get(0).getName());
        assertEquals(10, stocks.get(0).getQuantity());
        assertEquals(Date.valueOf("2023-01-01"), stocks.get(0).getStockDateOfPurchase());
        assertEquals(Date.valueOf("2023-12-31"), stocks.get(0).getStockExpiryDate());
    }

    @Test
    void testFindExpiredStock() throws SQLException {
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getInt("ItemStockID")).thenReturn(1);
        when(resultSet.getString("ItemCode")).thenReturn("001");
        when(resultSet.getString("item_name")).thenReturn("Milk");
        when(resultSet.getInt("Quantity")).thenReturn(10);
        when(resultSet.getDate("DateOfPurchase")).thenReturn(Date.valueOf("2023-01-01"));
        when(resultSet.getDate("ExpiryDate")).thenReturn(Date.valueOf("2022-12-31"));

        List<ItemStock> stocks = stockDAO.findExpiredStock();

        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertEquals(1, stocks.size());
        assertEquals(1, stocks.get(0).getItemStockID());
        assertEquals("001", stocks.get(0).getCode());
        assertEquals("Milk", stocks.get(0).getName());
        assertEquals(10, stocks.get(0).getQuantity());
        assertEquals(Date.valueOf("2023-01-01"), stocks.get(0).getStockDateOfPurchase());
        assertEquals(Date.valueOf("2022-12-31"), stocks.get(0).getStockExpiryDate());
    }

    @Test
    void testRemoveExpiredStock() throws SQLException {
        ItemStock stock1 = new ItemStock(1, "001", "Milk", 10, Date.valueOf("2023-01-01"),
                Date.valueOf("2022-12-31"));
        ItemStock stock2 = new ItemStock(2, "item2", "Another Item", 5, Date.valueOf("2023-02-01"),
                Date.valueOf("2022-11-30"));
        List<ItemStock> expiredStocks = Arrays.asList(stock1, stock2);

        stockDAO.removeExpiredStock(expiredStocks);

        verify(statement, times(2)).setInt(anyInt(), anyInt());
        verify(statement, times(2)).executeUpdate();
    }

    @Test
    void testRemoveStockById() throws SQLException {
        int itemStockID = 1;

        stockDAO.removeStockById(itemStockID);

        verify(statement).setInt(1, itemStockID);
        verify(statement).executeUpdate();
    }

    @Test
    void testUpdateStockQuantitySQLException() throws SQLException {
        int itemStockID = 1;
        int newQuantity = 20;
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException("Database error"));

        StockDAOImpl.StockDAOException exception = assertThrows(StockDAOImpl.StockDAOException.class,
                () -> stockDAO.updateStockQuantity(itemStockID, newQuantity));
        assertEquals("Failed to update stock quantity", exception.getMessage());
    }

    @Test
    void testGetTotalAvailableQuantitySQLException() throws SQLException {
        String itemCode = "001";
        when(statement.executeQuery()).thenThrow(new SQLException("Database error"));

        StockDAOImpl.StockDAOException exception = assertThrows(StockDAOImpl.StockDAOException.class,
                () -> stockDAO.getTotalAvailableQuantity(itemCode));
        assertEquals("Failed to get available quantity", exception.getMessage());
    }

    @Test
    void testFindStockByItemCodeSQLException() throws SQLException {
        String itemCode = "001";
        when(statement.executeQuery()).thenThrow(new SQLException("Database error"));

        List<ItemStock> stocks = stockDAO.findStockByItemCode(itemCode);
        assertTrue(stocks.isEmpty());
    }

    @Test
    void testFindStockBelowReorderLevelSQLException() throws SQLException {
        int reorderLevel = 50;
        when(statement.executeQuery()).thenThrow(new SQLException("Database error"));

        List<ItemStock> stocks = stockDAO.findStockBelowReorderLevel(reorderLevel);
        assertTrue(stocks.isEmpty());
    }

    @Test
    void testFindAllStockDetailsSQLException() throws SQLException {
        when(statement.executeQuery()).thenThrow(new SQLException("Database error"));

        List<ItemStock> stocks = stockDAO.findAllStockDetails();
        assertTrue(stocks.isEmpty());
    }

    @Test
    void testFindExpiredStockSQLException() throws SQLException {
        when(statement.executeQuery()).thenThrow(new SQLException("Database error"));

        List<ItemStock> stocks = stockDAO.findExpiredStock();
        assertTrue(stocks.isEmpty());
    }

    @Test
    void testRemoveExpiredStockSQLException() throws SQLException {
        ItemStock stock = new ItemStock(1, "001", "Milk", 10, Date.valueOf("2023-01-01"),
                Date.valueOf("2022-12-31"));
        List<ItemStock> expiredStocks = Arrays.asList(stock);
        when(statement.executeUpdate()).thenThrow(new SQLException("Database error"));

        StockDAOImpl.StockDAOException exception = assertThrows(StockDAOImpl.StockDAOException.class,
                () -> stockDAO.removeExpiredStock(expiredStocks));
        assertEquals("Failed to remove expired stock", exception.getMessage());
    }

    @Test
    void testRemoveStockByIdSQLException() throws SQLException {
        int itemStockID = 1;
        when(statement.executeUpdate()).thenThrow(new SQLException("Database error"));

        StockDAOImpl.StockDAOException exception = assertThrows(StockDAOImpl.StockDAOException.class,
                () -> stockDAO.removeStockById(itemStockID));
        assertEquals("Failed to remove stock entry", exception.getMessage());
    }

}
