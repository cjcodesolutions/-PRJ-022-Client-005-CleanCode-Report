package test.domain.dao;

import main.domain.dao.BillDAOImpl;
import main.domain.model.Bill;
import main.domain.model.Item;
import main.domain.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class BillDAOImplTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement billStmt;

    @Mock
    private PreparedStatement transactionStmt;

    @Mock
    private ResultSet generatedKeys;

    @InjectMocks
    private BillDAOImpl billDAO;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(billStmt);
        when(connection.prepareStatement(anyString())).thenReturn(transactionStmt);
        when(billStmt.getGeneratedKeys()).thenReturn(generatedKeys);
    }

    @Test
    void testSaveBill() throws SQLException {
        // Create a Bill object
        Bill bill = new Bill.BillBuilder()
                .withBillDate(new Date())
                .withTotalAmount(20.0)
                .withCashTendered(120.0)
                .withChangeGiven(100.0)
                .build();

        // Create an Item and a Transaction object
        Item item = new Item("001", "Milk", 10.0);
        Transaction transaction = new Transaction();
        transaction.addItem(item, 2);
        bill.addTransaction(transaction);

        // Calculate the final price and change given
        bill.calculateFinalPriceAndChange();

        // Simulate generated keys behavior
        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getInt(1)).thenReturn(1);

        // Call the method under test
        billDAO.saveBill(bill);

        // Verify connection settings
        verify(connection).setAutoCommit(false);

        // Capture the set values
        ArgumentCaptor<java.sql.Date> dateCaptor = ArgumentCaptor.forClass(java.sql.Date.class);
        ArgumentCaptor<Double> totalAmountCaptor = ArgumentCaptor.forClass(Double.class);
        ArgumentCaptor<Double> discountAmountCaptor = ArgumentCaptor.forClass(Double.class);
        ArgumentCaptor<Double> taxAmountCaptor = ArgumentCaptor.forClass(Double.class);
        ArgumentCaptor<Double> finalPriceCaptor = ArgumentCaptor.forClass(Double.class);
        ArgumentCaptor<Double> cashTenderedCaptor = ArgumentCaptor.forClass(Double.class);
        ArgumentCaptor<Double> changeGivenCaptor = ArgumentCaptor.forClass(Double.class);

        // Verify and capture the values set on the PreparedStatement
        verify(billStmt).setDate(eq(1), dateCaptor.capture());
        verify(billStmt).setDouble(eq(2), totalAmountCaptor.capture());
        verify(billStmt).setDouble(eq(3), discountAmountCaptor.capture());
        verify(billStmt).setDouble(eq(4), taxAmountCaptor.capture());
        verify(billStmt).setDouble(eq(5), finalPriceCaptor.capture());
        verify(billStmt).setDouble(eq(6), cashTenderedCaptor.capture());
        verify(billStmt).setDouble(eq(7), changeGivenCaptor.capture());
        verify(billStmt).executeUpdate();

        // Assert captured values
        assertEquals(20.0, totalAmountCaptor.getValue(), 0.01); // totalAmount
        assertEquals(bill.getDiscountAmount(), discountAmountCaptor.getValue(), 0.01); // discountAmount
        assertEquals(bill.getTaxAmount(), taxAmountCaptor.getValue(), 0.01); // taxAmount
        assertEquals(bill.getFinalPrice(), finalPriceCaptor.getValue(), 0.01); // finalPrice
        assertEquals(120.0, cashTenderedCaptor.getValue(), 0.01); // cashTendered
        assertEquals(99.0, changeGivenCaptor.getValue(), 0.01); // changeGiven

        // Verify transaction statement
        verify(transactionStmt, times(1)).setInt(eq(1), eq(1));
        verify(transactionStmt, times(1)).setString(eq(2), eq("001"));
        verify(transactionStmt, times(1)).setInt(eq(3), eq(2));
        verify(transactionStmt, times(1)).setDouble(eq(4), eq(20.0));
        verify(transactionStmt, times(1)).executeUpdate();

        // Verify connection commit and reset
        verify(connection).commit();
        verify(connection).setAutoCommit(true);
    }

    @Test
    void testSaveBillSQLException() throws SQLException {
        Bill bill = new Bill.BillBuilder()
                .withBillDate(new Date())
                .withTotalAmount(100.0)
                .withCashTendered(120.0)
                .withChangeGiven(20.0)
                .build();

        Item item = new Item("001", "Milk", 10.0);
        Transaction transaction = new Transaction();
        transaction.addItem(item, 2);
        bill.addTransaction(transaction);

        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getInt(1)).thenReturn(1);

        doThrow(new SQLException("Test SQLException")).when(billStmt).executeUpdate();

        billDAO.saveBill(bill);

        verify(connection).setAutoCommit(false);
        verify(connection).rollback();
        verify(connection).setAutoCommit(true);
    }
}
