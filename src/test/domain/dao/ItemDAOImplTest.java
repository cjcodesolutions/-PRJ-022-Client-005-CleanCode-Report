package test.domain.dao;

import main.domain.dao.ItemDAOImpl;
import main.domain.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class ItemDAOImplTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private ItemDAOImpl itemDAO;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
    }

    @Test
    void testFindItemByCode_ItemFound() throws SQLException {
        String itemCode = "001";
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("item_code")).thenReturn(itemCode);
        when(resultSet.getString("item_name")).thenReturn("Milk");
        when(resultSet.getDouble("item_price")).thenReturn(10.0);

        Item item = itemDAO.findItemByCode(itemCode);

        verify(statement).setString(1, itemCode);
        verify(statement).executeQuery();
        verify(resultSet).next();
        verify(resultSet).getString("item_code");
        verify(resultSet).getString("item_name");
        verify(resultSet).getDouble("item_price");

        assertEquals(itemCode, item.getCode());
        assertEquals("Milk", item.getName());
        assertEquals(10.0, item.getPrice());
    }

    @Test
    void testFindItemByCode_ItemNotFound() throws SQLException {
        String itemCode = "001";
        when(resultSet.next()).thenReturn(false);

        Item item = itemDAO.findItemByCode(itemCode);

        verify(statement).setString(1, itemCode);
        verify(statement).executeQuery();
        verify(resultSet).next();

        assertNull(item);
    }

    @Test
    void testFindItemByCode_SQLException() throws SQLException {
        String itemCode = "001";
        when(statement.executeQuery()).thenThrow(new SQLException("Test SQLException"));

        try {
            itemDAO.findItemByCode(itemCode);
        } catch (RuntimeException e) {
            assertEquals("Error finding item by code", e.getMessage());
            assertEquals(SQLException.class, e.getCause().getClass());
        }

        verify(statement).setString(1, itemCode);
        verify(statement).executeQuery();
    }
}
