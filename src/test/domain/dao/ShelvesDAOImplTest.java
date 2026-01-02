package test.domain.dao;

import main.domain.dao.ShelvesDAOImpl;
import main.domain.dao.ShelvesDAOImpl.ShelvesDAOException;
import main.domain.model.Shelf;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ShelvesDAOImplTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private ShelvesDAOImpl shelvesDAO;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        doNothing().when(statement).close();
        doNothing().when(resultSet).close();
    }

    @Test
    void testFindShelvesByItemCode() throws SQLException {
        String itemCode = "001";
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getString("ItemCode")).thenReturn(itemCode);
        when(resultSet.getInt("Quantity")).thenReturn(10);
        when(resultSet.getDate("MovedDate")).thenReturn(Date.valueOf("2023-01-01"));
        when(resultSet.getDate("ExpiryDate")).thenReturn(Date.valueOf("2023-12-31"));

        List<Shelf> shelves = shelvesDAO.findShelvesByItemCode(itemCode);

        verify(statement).setString(1, itemCode);
        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertEquals(1, shelves.size());
        assertEquals(itemCode, shelves.get(0).getCode());
        assertEquals(10, shelves.get(0).getQuantity());
        assertEquals(Date.valueOf("2023-01-01"), shelves.get(0).getMovedDate());
        assertEquals(Date.valueOf("2023-12-31"), shelves.get(0).getExpiryDate());
    }

    @Test
    void testAddOrUpdateShelf() throws SQLException {
        Shelf shelf = new Shelf("001", 10, Date.valueOf("2023-01-01"), Date.valueOf("2023-12-31"));

        shelvesDAO.addOrUpdateShelf(shelf);

        verify(statement).setString(1, shelf.getCode());
        verify(statement).setInt(2, shelf.getQuantity());
        verify(statement).setDate(3, shelf.getMovedDate());
        verify(statement).setDate(4, shelf.getExpiryDate());
        verify(statement).setInt(5, shelf.getQuantity());
        verify(statement).executeUpdate();
    }

    @Test
    void testGetAllItemCodes() throws SQLException {
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getString("ItemCode")).thenReturn("001");

        List<String> itemCodes = shelvesDAO.getAllItemCodes();

        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertEquals(1, itemCodes.size());
        assertEquals("001", itemCodes.get(0));
    }

    @Test
    void testFindShelfByItemCodeAndExpiryDate() throws SQLException {
        String itemCode = "001";
        Date expiryDate = Date.valueOf("2023-12-31");
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getString("ItemCode")).thenReturn(itemCode);
        when(resultSet.getInt("Quantity")).thenReturn(10);
        when(resultSet.getDate("MovedDate")).thenReturn(Date.valueOf("2023-01-01"));
        when(resultSet.getDate("ExpiryDate")).thenReturn(expiryDate);

        Shelf shelf = shelvesDAO.findShelfByItemCodeAndExpiryDate(itemCode, expiryDate);

        verify(statement).setString(1, itemCode);
        verify(statement).setString(2, expiryDate.toString());
        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertNotNull(shelf);
        assertEquals(itemCode, shelf.getCode());
        assertEquals(10, shelf.getQuantity());
        assertEquals(Date.valueOf("2023-01-01"), shelf.getMovedDate());
        assertEquals(expiryDate, shelf.getExpiryDate());
    }

    @Test
    void testUpdateShelf() throws SQLException {
        Shelf shelf = new Shelf("001", 10, Date.valueOf("2023-01-01"), Date.valueOf("2023-12-31"));

        shelvesDAO.updateShelf(shelf);

        verify(statement).setInt(1, shelf.getQuantity());
        verify(statement).setDate(2, shelf.getMovedDate());
        verify(statement).setDate(3, shelf.getExpiryDate());
        verify(statement).setString(4, shelf.getCode());
        verify(statement).setDate(5, shelf.getExpiryDate());
        verify(statement).executeUpdate();
    }

    @Test
    void testAddShelf() throws SQLException {
        Shelf shelf = new Shelf("001", 10, Date.valueOf("2023-01-01"), Date.valueOf("2023-12-31"));

        shelvesDAO.addShelf(shelf);

        verify(statement).setString(1, shelf.getCode());
        verify(statement).setInt(2, shelf.getQuantity());
        verify(statement).setDate(3, shelf.getMovedDate());
        verify(statement).setDate(4, shelf.getExpiryDate());
        verify(statement).executeUpdate();
    }

    @Test
    void testDeleteShelf() throws SQLException {
        Shelf shelf = new Shelf("001", 10, Date.valueOf("2023-01-01"), Date.valueOf("2023-12-31"));

        shelvesDAO.deleteShelf(shelf);

        verify(statement).setString(1, shelf.getCode());
        verify(statement).setDate(2, shelf.getExpiryDate());
        verify(statement).executeUpdate();
    }

    @Test
    void testFindExpiredShelves() throws SQLException {
        when(resultSet.next()).thenReturn(true).thenReturn(false);
        when(resultSet.getString("ItemCode")).thenReturn("001");
        when(resultSet.getInt("Quantity")).thenReturn(10);
        when(resultSet.getDate("MovedDate")).thenReturn(Date.valueOf("2023-01-01"));
        when(resultSet.getDate("ExpiryDate")).thenReturn(Date.valueOf("2023-12-31"));

        List<Shelf> shelves = shelvesDAO.findExpiredShelves();

        verify(statement).executeQuery();
        verify(resultSet, times(2)).next();

        assertEquals(1, shelves.size());
        assertEquals("001", shelves.get(0).getCode());
        assertEquals(10, shelves.get(0).getQuantity());
        assertEquals(Date.valueOf("2023-01-01"), shelves.get(0).getMovedDate());
        assertEquals(Date.valueOf("2023-12-31"), shelves.get(0).getExpiryDate());
    }

    @Test
    void testRemoveExpiredShelves() throws SQLException {
        Shelf shelf1 = new Shelf("001", 10, Date.valueOf("2023-01-01"), Date.valueOf("2023-12-31"));
        Shelf shelf2 = new Shelf("item2", 5, Date.valueOf("2023-02-01"), Date.valueOf("2023-11-30"));
        List<Shelf> expiredShelves = Arrays.asList(shelf1, shelf2);

        shelvesDAO.removeExpiredShelves(expiredShelves);

        verify(statement, times(2)).setString(anyInt(), anyString());
        verify(statement, times(2)).setDate(anyInt(), any(Date.class));
        verify(statement, times(2)).executeUpdate();
    }

    @Test
    void testUpdateShelfQuantityAndRemoveIfZero() throws SQLException {
        String itemCode = "001";
        int quantitySold = 15;

        // Mock the shelves to be returned
        Shelf shelf1 = new Shelf(itemCode, 10, Date.valueOf("2023-01-01"), Date.valueOf("2023-12-31"));
        Shelf shelf2 = new Shelf(itemCode, 10, Date.valueOf("2023-02-01"), Date.valueOf("2023-11-30"));
        List<Shelf> shelves = Arrays.asList(shelf1, shelf2);

        // Create a partial mock to call real methods unless specifically stubbed
        ShelvesDAOImpl shelvesDAO = spy(new ShelvesDAOImpl(connection));

        // Mock the findShelvesByItemCode method
        doReturn(shelves).when(shelvesDAO).findShelvesByItemCode(itemCode);

        // Mock the delete and update methods
        doNothing().when(shelvesDAO).deleteShelf(any(Shelf.class));
        doNothing().when(shelvesDAO).updateShelf(any(Shelf.class));

        // Invoke the method to test
        shelvesDAO.updateShelfQuantityAndRemoveIfZero(itemCode, quantitySold);

        // Verify the correct updates and deletions using argument matchers
        verify(shelvesDAO).deleteShelf(argThat(shelf -> shelf.getCode().equals(itemCode) && shelf.getQuantity() == 10));
        verify(shelvesDAO).updateShelf(argThat(shelf -> shelf.getCode().equals(itemCode) && shelf.getQuantity() == 5));
    }

    @Test
    void testAddOrUpdateShelfSQLException() throws SQLException {
        doThrow(new SQLException("Database error")).when(statement).executeUpdate();
        Shelf shelf = new Shelf("itemCode", 10, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis()));
        doReturn(statement).when(connection).prepareStatement(anyString());

        ShelvesDAOException exception = assertThrows(ShelvesDAOException.class,
                () -> shelvesDAO.addOrUpdateShelf(shelf));
        assertEquals("Failed to add or update shelf", exception.getMessage());
    }

    @Test
    void testUpdateShelfSQLException() throws SQLException {
        doThrow(new SQLException("Database error")).when(statement).executeUpdate();
        Shelf shelf = new Shelf("itemCode", 10, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis()));
        doReturn(statement).when(connection).prepareStatement(anyString());

        ShelvesDAOException exception = assertThrows(ShelvesDAOException.class, () -> shelvesDAO.updateShelf(shelf));
        assertEquals("Failed to update shelf", exception.getMessage());
    }

    @Test
    void testAddShelfSQLException() throws SQLException {
        doThrow(new SQLException("Database error")).when(statement).executeUpdate();
        Shelf shelf = new Shelf("itemCode", 10, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis()));
        doReturn(statement).when(connection).prepareStatement(anyString());

        ShelvesDAOException exception = assertThrows(ShelvesDAOException.class, () -> shelvesDAO.addShelf(shelf));
        assertEquals("Failed to add shelf", exception.getMessage());
    }

    @Test
    void testDeleteShelfSQLException() throws SQLException {
        doThrow(new SQLException("Database error")).when(statement).executeUpdate();
        Shelf shelf = new Shelf("itemCode", 10, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis()));
        doReturn(statement).when(connection).prepareStatement(anyString());

        ShelvesDAOException exception = assertThrows(ShelvesDAOException.class, () -> shelvesDAO.deleteShelf(shelf));
        assertEquals("Failed to delete shelf", exception.getMessage());
    }

    @Test
    void testRemoveExpiredShelvesSQLException() throws SQLException {
        doThrow(new SQLException("Database error")).when(statement).executeUpdate();
        Shelf shelf = new Shelf("itemCode", 10, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis()));
        List<Shelf> expiredShelves = List.of(shelf);
        doReturn(statement).when(connection).prepareStatement(anyString());

        ShelvesDAOException exception = assertThrows(ShelvesDAOException.class,
                () -> shelvesDAO.removeExpiredShelves(expiredShelves));
        assertEquals("Failed to remove expired shelves", exception.getMessage());
    }

    @Test
    void testUpdateShelfQuantityAndRemoveIfZeroSQLException() throws SQLException {
        doThrow(new SQLException("Database error")).when(statement).executeUpdate();
        Shelf shelf = new Shelf("itemCode", 10, new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis()));
        doReturn(statement).when(connection).prepareStatement(anyString());
        doReturn(statement).when(connection).createStatement();
        doReturn(resultSet).when(statement).executeQuery(anyString());
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("ItemCode")).thenReturn(shelf.getCode());
        when(resultSet.getInt("Quantity")).thenReturn(shelf.getQuantity());
        when(resultSet.getDate("MovedDate")).thenReturn(shelf.getMovedDate());
        when(resultSet.getDate("ExpiryDate")).thenReturn(shelf.getExpiryDate());

        ShelvesDAOException exception = assertThrows(ShelvesDAOException.class,
                () -> shelvesDAO.updateShelfQuantityAndRemoveIfZero(shelf.getCode(), 5));
        assertEquals("Failed to update shelf", exception.getMessage());
    }

}
