package test.strategies.report;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Date;
import java.util.*;

import main.domain.model.*;
import main.reports.ReportRequest;
import main.strategies.report.ReportProcessingStrategyImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReportProcessingStrategyImplTest {

    private ReportProcessingStrategyImpl processingStrategy;

    @BeforeEach
    public void setUp() {
        processingStrategy = new ReportProcessingStrategyImpl();
    }

    @Test
    public void testProcessDailySalesData() {
        ReportRequest request = new ReportRequest("DailySales");
        List<Transaction> transactions = Arrays.asList(
                new TransactionBuilder().setItemId("item1").setQuantity(5).setTotalPrice(50.0).setItemName("Item 1")
                        .build(),
                new TransactionBuilder().setItemId("item2").setQuantity(3).setTotalPrice(30.0).setItemName("Item 2")
                        .build());
        request.setTransactions(transactions);

        processingStrategy.processData(request);

        Map<String, Integer> itemQuantities = request.getProcessedData("itemQuantities");
        Map<String, Double> itemRevenues = request.getProcessedData("itemRevenues");
        Map<String, String> itemNames = request.getProcessedData("itemNames");
        double totalRevenue = request.getProcessedData("totalRevenue");

        assertNotNull(itemQuantities);
        assertEquals(2, itemQuantities.size());
        assertEquals(5, itemQuantities.get("item1"));
        assertEquals(3, itemQuantities.get("item2"));

        assertNotNull(itemRevenues);
        assertEquals(2, itemRevenues.size());
        assertEquals(50.0, itemRevenues.get("item1"));
        assertEquals(30.0, itemRevenues.get("item2"));

        assertNotNull(itemNames);
        assertEquals(2, itemNames.size());
        assertEquals("Item 1", itemNames.get("item1"));
        assertEquals("Item 2", itemNames.get("item2"));

        assertEquals(80.0, totalRevenue, 0.01);
    }

    @Test
    public void testProcessReshelvedItemsData() {
        ReportRequest request = new ReportRequest("ReshelvedItems");
        List<ReshelvedItemLogger> reshelvedItems = new ArrayList<>();

        ReshelvedItemLogger item1 = new ReshelvedItemLogger();
        item1.setItemCode("item1");
        item1.setItemName("Item 1");
        item1.setQuantity(10);

        ReshelvedItemLogger item2 = new ReshelvedItemLogger();
        item2.setItemCode("item2");
        item2.setItemName("Item 2");
        item2.setQuantity(20);

        reshelvedItems.add(item1);
        reshelvedItems.add(item2);

        request.setProcessedData("reshelvedItems", reshelvedItems);

        processingStrategy.processData(request);

        Map<String, Integer> itemQuantities = request.getProcessedData("itemQuantities");
        Map<String, String> itemNames = request.getProcessedData("itemNames");
        double totalReshelved = request.getProcessedData("totalReshelved");

        assertNotNull(itemQuantities);
        assertEquals(2, itemQuantities.size());
        assertEquals(10, itemQuantities.get("item1"));
        assertEquals(20, itemQuantities.get("item2"));

        assertNotNull(itemNames);
        assertEquals(2, itemNames.size());
        assertEquals("Item 1", itemNames.get("item1"));
        assertEquals("Item 2", itemNames.get("item2"));

        assertEquals(30.0, totalReshelved, 0.01);
    }

    @Test
    public void testProcessReorderStockData() {
        ReportRequest request = new ReportRequest("ReorderStock");
        List<ItemStock> items = Arrays.asList(
                new ItemStock(1, "item1", "Item 1", 5, new Date(System.currentTimeMillis()),
                        new Date(System.currentTimeMillis())),
                new ItemStock(2, "item2", "Item 2", 10, new Date(System.currentTimeMillis()),
                        new Date(System.currentTimeMillis())));

        request.setProcessedData("reorderStockItems", items);

        processingStrategy.processData(request);

        Map<String, Integer> itemQuantities = request.getProcessedData("itemQuantities");
        Map<String, String> itemNames = request.getProcessedData("itemNames");
        double totalItems = request.getProcessedData("totalItems");

        assertNotNull(itemQuantities);
        assertEquals(2, itemQuantities.size());
        assertEquals(5, itemQuantities.get("item1"));
        assertEquals(10, itemQuantities.get("item2"));

        assertNotNull(itemNames);
        assertEquals(2, itemNames.size());
        assertEquals("Item 1", itemNames.get("item1"));
        assertEquals("Item 2", itemNames.get("item2"));

        assertEquals(15.0, totalItems, 0.01);
    }

    @Test
    public void testProcessStockData() {
        ReportRequest request = new ReportRequest("Stock");
        List<ItemStock> items = Arrays.asList(
                new ItemStock(1, "item1", "Item 1", 5, new Date(System.currentTimeMillis()),
                        new Date(System.currentTimeMillis())),
                new ItemStock(2, "item2", "Item 2", 10, new Date(System.currentTimeMillis()),
                        new Date(System.currentTimeMillis())));

        request.setProcessedData("stockItems", items);

        processingStrategy.processData(request);

        Map<String, Integer> itemQuantities = request.getProcessedData("itemQuantities");
        Map<String, String> itemNames = request.getProcessedData("itemNames");
        Map<String, Date> itemPurchaseDates = request.getProcessedData("itemPurchaseDates");
        Map<String, Date> itemExpiryDates = request.getProcessedData("itemExpiryDates");

        assertNotNull(itemQuantities);
        assertEquals(2, itemQuantities.size());
        assertEquals(5, itemQuantities.get("item1"));
        assertEquals(10, itemQuantities.get("item2"));

        assertNotNull(itemNames);
        assertEquals(2, itemNames.size());
        assertEquals("Item 1", itemNames.get("item1"));
        assertEquals("Item 2", itemNames.get("item2"));

        assertNotNull(itemPurchaseDates);
        assertEquals(2, itemPurchaseDates.size());
        assertNotNull(itemPurchaseDates.get("item1"));
        assertNotNull(itemPurchaseDates.get("item2"));

        assertNotNull(itemExpiryDates);
        assertEquals(2, itemExpiryDates.size());
        assertNotNull(itemExpiryDates.get("item1"));
        assertNotNull(itemExpiryDates.get("item2"));
    }

    @Test
    public void testProcessBillData() {
        ReportRequest request = new ReportRequest("Bill");
        List<Bill> bills = Arrays.asList(
                new Bill.BillBuilder().withBillId(1).withBillDate(new Date(System.currentTimeMillis()))
                        .withTotalAmount(100.0)
                        .withDiscountAmount(10.0).withTaxAmount(5.0).withFinalPrice(95.0).withCashTendered(100.0)
                        .withChangeGiven(5.0).build(),
                new Bill.BillBuilder().withBillId(2).withBillDate(new Date(System.currentTimeMillis()))
                        .withTotalAmount(200.0)
                        .withDiscountAmount(20.0).withTaxAmount(10.0).withFinalPrice(190.0).withCashTendered(200.0)
                        .withChangeGiven(10.0).build());
        request.setProcessedData("bills", bills);

        processingStrategy.processData(request);

        List<Bill> processedBills = request.getProcessedData("processedBills");

        assertNotNull(processedBills);
        assertEquals(2, processedBills.size());
        assertEquals(1, processedBills.get(0).getBillId());
        assertEquals(2, processedBills.get(1).getBillId());
    }

    @Test
    public void testProcessDataWithUnknownReportType() {
        ReportRequest request = new ReportRequest("UnknownType");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            processingStrategy.processData(request);
        });

        String expectedMessage = "Unknown report type: UnknownType";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

}
