package test.strategies.report;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Date;
import java.util.*;

import main.domain.model.Bill;
import main.domain.model.ItemStock;
import main.reports.ReportRequest;
import main.strategies.report.ReportFormattingStrategyImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReportFormattingStrategyImplTest {

    private ReportFormattingStrategyImpl formattingStrategy;

    @BeforeEach
    public void setUp() {
        formattingStrategy = new ReportFormattingStrategyImpl();
    }

    @Test
    public void testFormatDailySalesData() {
        ReportRequest request = new ReportRequest("DailySales");
        Map<String, Integer> itemQuantities = Map.of("item1", 5, "item2", 3);
        Map<String, Double> itemRevenues = Map.of("item1", 50.0, "item2", 30.0);
        Map<String, String> itemNames = Map.of("item1", "Item 1", "item2", "Item 2");
        double totalRevenue = 80.0;

        request.setProcessedData("itemQuantities", itemQuantities);
        request.setProcessedData("itemRevenues", itemRevenues);
        request.setProcessedData("itemNames", itemNames);
        request.setProcessedData("totalRevenue", totalRevenue);

        formattingStrategy.formatData(request);

        String formattedData = request.getProcessedData("formattedData");
        assertNotNull(formattedData);
        assertTrue(formattedData.contains("Daily Sales Report"));
        assertTrue(formattedData.contains("Code"));
        assertTrue(formattedData.contains("Name"));
        assertTrue(formattedData.contains("Quantity"));
        assertTrue(formattedData.contains("Revenue"));
        assertTrue(formattedData.matches("(?s).*Total Revenue:\\s+80\\.00.*"));
    }

    @Test
    public void testFormatReshelvedItemsData() {
        ReportRequest request = new ReportRequest("ReshelvedItems");
        Map<String, Integer> itemQuantities = Map.of("item1", 10, "item2", 20);
        Map<String, String> itemNames = Map.of("item1", "Item 1", "item2", "Item 2");
        double totalReshelved = 30.0;

        request.setProcessedData("itemQuantities", itemQuantities);
        request.setProcessedData("itemNames", itemNames);
        request.setProcessedData("totalReshelved", totalReshelved);

        formattingStrategy.formatData(request);

        String formattedData = request.getProcessedData("formattedData");
        assertNotNull(formattedData);

        // Verify the title
        assertTrue(formattedData.contains("Reshelved Items Report"));

        // Verify the headers
        assertTrue(formattedData.contains("Code"));
        assertTrue(formattedData.contains("Name"));
        assertTrue(formattedData.contains("Quantity"));

        // Verify the items
        assertTrue(formattedData.contains("item1            Item 1           10"));
        assertTrue(formattedData.contains("item2            Item 2           20"));

        // Verify the footer
        assertTrue(formattedData.contains("Total Reshelved:                              30.00"));
    }

    @Test
    public void testFormatReorderStockData() {
        ReportRequest request = new ReportRequest("ReorderStock");
        Map<String, Integer> itemQuantities = Map.of("item1", 5, "item2", 10);
        Map<String, String> itemNames = Map.of("item1", "Item 1", "item2", "Item 2");
        double totalItems = 15.0;
    
        request.setProcessedData("itemQuantities", itemQuantities);
        request.setProcessedData("itemNames", itemNames);
        request.setProcessedData("totalItems", totalItems);
    
        formattingStrategy.formatData(request);
    
        String formattedData = request.getProcessedData("formattedData");
        assertNotNull(formattedData);
    
        // Verify the title
        assertTrue(formattedData.contains("Reorder Stock Report"));
    
        // Verify the headers
        assertTrue(formattedData.contains("Code"));
        assertTrue(formattedData.contains("Name"));
        assertTrue(formattedData.contains("Quantity"));
    
        // Verify the items
        assertTrue(formattedData.contains("item1            Item 1           5"));
        assertTrue(formattedData.contains("item2            Item 2           10"));
    
        // Verify the footer
        assertTrue(formattedData.matches("(?s).*Available Quantity:\\s+15\\.00.*"));
    }
    


    @Test
    public void testFormatStockData() {
        ReportRequest request = new ReportRequest("Stock");
        List<ItemStock> items = Arrays.asList(
                new ItemStock(1, "item1", "Item 1", 5, new Date(System.currentTimeMillis()),
                        new Date(System.currentTimeMillis())),
                new ItemStock(2, "item2", "Item 2", 10, new Date(System.currentTimeMillis()),
                        new Date(System.currentTimeMillis())));

        request.setProcessedData("processedStockItems", items);

        formattingStrategy.formatData(request);

        String formattedData = request.getProcessedData("formattedData");
        assertNotNull(formattedData);
        assertTrue(formattedData.contains("Stock Report"));
        assertTrue(formattedData.contains("Code"));
        assertTrue(formattedData.contains("Name"));
        assertTrue(formattedData.contains("Date of Purchase"));
        assertTrue(formattedData.contains("Quantity"));
        assertTrue(formattedData.contains("Expiry Date"));
    }

    @Test
    public void testFormatBillData() {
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
        request.setProcessedData("processedBills", bills);

        formattingStrategy.formatData(request);

        String formattedData = request.getProcessedData("formattedData");
        assertNotNull(formattedData);
        assertTrue(formattedData.contains("Bill Report"));
        assertTrue(formattedData.contains("Bill ID"));
        assertTrue(formattedData.contains("Bill Date"));
        assertTrue(formattedData.contains("Total Price"));
        assertTrue(formattedData.contains("Discount"));
        assertTrue(formattedData.contains("Tax"));
        assertTrue(formattedData.contains("Final Price"));
        assertTrue(formattedData.contains("Cash Tendered"));
        assertTrue(formattedData.contains("Change"));
    }
}
