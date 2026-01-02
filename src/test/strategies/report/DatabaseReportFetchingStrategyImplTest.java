package test.strategies.report;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import main.domain.dao.StockDAO;
import main.domain.model.*;
import main.reports.ReportRequest;
import main.strategies.report.DatabaseReportFetchingStrategyImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class DatabaseReportFetchingStrategyImplTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @Mock
    private StockDAO stockDAO;

    private DatabaseReportFetchingStrategyImpl fetchingStrategy;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        fetchingStrategy = new DatabaseReportFetchingStrategyImpl(connection, stockDAO);
    }

    @Test
    public void testFetchDailySalesData() throws SQLException {
        ReportRequest request = new ReportRequest("DailySales");
        request.setParameter("reportDate", "2023-01-01");

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("transaction_id")).thenReturn(1);
        when(resultSet.getInt("bill_id")).thenReturn(1);
        when(resultSet.getString("item_id")).thenReturn("item1");
        when(resultSet.getInt("quantity")).thenReturn(5);
        when(resultSet.getDouble("total_price")).thenReturn(50.0);
        when(resultSet.getString("item_name")).thenReturn("Item 1");

        fetchingStrategy.fetchData(request);

        List<Transaction> transactions = request.getTransactions();
        assertNotNull(transactions);
        assertEquals(1, transactions.size());
        Transaction transaction = transactions.get(0);
        assertEquals(1, transaction.getId());
        assertEquals(1, transaction.getBillId());
        assertEquals("item1", transaction.getItemId());
        assertEquals(5, transaction.getQuantity());
        assertEquals(50.0, transaction.getTotalPrice());
        assertEquals("Item 1", transaction.getItemName());

        verify(connection).prepareStatement(anyString());
        verify(preparedStatement).setString(1, "2023-01-01");
        verify(preparedStatement).executeQuery();
        verify(resultSet, times(2)).next();
    }

    @Test
    public void testFetchReshelvedItemsData() throws SQLException {
        ReportRequest request = new ReportRequest("ReshelvedItems");
        request.setParameter("reportDate", "2023-01-01");

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("ItemCode")).thenReturn("item1");
        when(resultSet.getInt("total_quantity")).thenReturn(10);
        when(resultSet.getString("item_name")).thenReturn("Item 1");

        fetchingStrategy.fetchData(request);

        List<ReshelvedItemLogger> reshelvedItems = request.getProcessedData("reshelvedItems");
        assertNotNull(reshelvedItems);
        assertEquals(1, reshelvedItems.size());
        ReshelvedItemLogger item = reshelvedItems.get(0);
        assertEquals("item1", item.getItemCode());
        assertEquals(10, item.getQuantity());
        assertEquals("Item 1", item.getItemName());

        verify(connection).prepareStatement(anyString());
        verify(preparedStatement).setString(1, "2023-01-01");
        verify(preparedStatement).executeQuery();
        verify(resultSet, times(2)).next();
    }

    @Test
    public void testFetchReorderStockData() {
        ReportRequest request = new ReportRequest("ReorderStock");
        List<ItemStock> items = Arrays.asList(
            new ItemStock(1, "item1", "Item 1", 5, new java.sql.Date(System.currentTimeMillis()), new java.sql.Date(System.currentTimeMillis())),
            new ItemStock(2, "item2", "Item 2", 10, new java.sql.Date(System.currentTimeMillis()), new java.sql.Date(System.currentTimeMillis()))
        );
        when(stockDAO.findStockBelowReorderLevel(50)).thenReturn(items);

        fetchingStrategy.fetchData(request);

        List<ItemStock> reorderStockItems = request.getProcessedData("reorderStockItems");
        assertNotNull(reorderStockItems);
        assertEquals(2, reorderStockItems.size());
        assertEquals(items, reorderStockItems);

        verify(stockDAO).findStockBelowReorderLevel(50);
    }

    @Test
    public void testFetchStockData() {
        ReportRequest request = new ReportRequest("Stock");
        List<ItemStock> items = Arrays.asList(
            new ItemStock(1, "item1", "Item 1", 5, new java.sql.Date(System.currentTimeMillis()), new java.sql.Date(System.currentTimeMillis())),
            new ItemStock(2, "item2", "Item 2", 10, new java.sql.Date(System.currentTimeMillis()), new java.sql.Date(System.currentTimeMillis()))
        );
        when(stockDAO.findAllStockDetails()).thenReturn(items);

        fetchingStrategy.fetchData(request);

        List<ItemStock> stockItems = request.getProcessedData("stockItems");
        assertNotNull(stockItems);
        assertEquals(2, stockItems.size());
        assertEquals(items, stockItems);

        verify(stockDAO).findAllStockDetails();
    }

    @Test
    public void testFetchBillData() throws SQLException {
        ReportRequest request = new ReportRequest("Bill");
        request.setParameter("reportDate", "2023-01-01");

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("bill_id")).thenReturn(1);
        when(resultSet.getDate("bill_date")).thenReturn(new java.sql.Date(System.currentTimeMillis()));
        when(resultSet.getDouble("total_price")).thenReturn(100.0);
        when(resultSet.getDouble("discount_amount")).thenReturn(10.0);
        when(resultSet.getDouble("tax_amount")).thenReturn(5.0);
        when(resultSet.getDouble("final_price")).thenReturn(95.0);
        when(resultSet.getDouble("cash_tendered")).thenReturn(100.0);
        when(resultSet.getDouble("change_amount")).thenReturn(5.0);

        fetchingStrategy.fetchData(request);

        List<Bill> bills = request.getProcessedData("bills");
        assertNotNull(bills);
        assertEquals(1, bills.size());
        Bill bill = bills.get(0);
        assertEquals(1, bill.getBillId());
        assertNotNull(bill.getBillDate());
        assertEquals(100.0, bill.getTotalAmount());
        assertEquals(10.0, bill.getDiscountAmount());
        assertEquals(5.0, bill.getTaxAmount());
        assertEquals(95.0, bill.getFinalPrice());
        assertEquals(100.0, bill.getCashTendered());
        assertEquals(5.0, bill.getChangeGiven());

        verify(connection).prepareStatement(anyString());
        verify(preparedStatement).setString(1, "2023-01-01");
        verify(preparedStatement).executeQuery();
        verify(resultSet, times(2)).next();
    }

    @Test
    public void testFetchAllBillsData() throws SQLException {
        ReportRequest request = new ReportRequest("Bill");

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("bill_id")).thenReturn(1);
        when(resultSet.getDate("bill_date")).thenReturn(new java.sql.Date(System.currentTimeMillis()));
        when(resultSet.getDouble("total_price")).thenReturn(100.0);
        when(resultSet.getDouble("discount_amount")).thenReturn(10.0);
        when(resultSet.getDouble("tax_amount")).thenReturn(5.0);
        when(resultSet.getDouble("final_price")).thenReturn(95.0);
        when(resultSet.getDouble("cash_tendered")).thenReturn(100.0);
        when(resultSet.getDouble("change_amount")).thenReturn(5.0);

        fetchingStrategy.fetchData(request);

        List<Bill> bills = request.getProcessedData("bills");
        assertNotNull(bills);
        assertEquals(1, bills.size());
        Bill bill = bills.get(0);
        assertEquals(1, bill.getBillId());
        assertNotNull(bill.getBillDate());
        assertEquals(100.0, bill.getTotalAmount());
        assertEquals(10.0, bill.getDiscountAmount());
        assertEquals(5.0, bill.getTaxAmount());
        assertEquals(95.0, bill.getFinalPrice());
        assertEquals(100.0, bill.getCashTendered());
        assertEquals(5.0, bill.getChangeGiven());

        verify(connection).prepareStatement(anyString());
        verify(preparedStatement).executeQuery();
        verify(resultSet, times(2)).next();
    }
}
