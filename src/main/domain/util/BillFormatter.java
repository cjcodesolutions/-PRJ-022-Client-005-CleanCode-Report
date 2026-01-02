package main.domain.util;

import java.text.SimpleDateFormat;
import main.domain.model.Bill;
import main.domain.model.Transaction;

public class BillFormatter {
    public static String format(Bill bill) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        StringBuilder billDetails = new StringBuilder();

        billDetails.append("Bill ID: ").append(bill.getBillId()).append("\n")
                .append("Date: ").append(dateFormat.format(bill.getBillDate())).append("\n\n");

        billDetails.append(
                String.format("%-15s %-10s %-12s %-12s\n", "Item Name", "Quantity", "Item Price", "Total Price"));
        billDetails.append("---------------------------------------------------\n");

        for (Transaction transaction : bill.getTransactions()) {
            for (Transaction.TransactionItem item : transaction.getItemQuantities()) {
                billDetails.append(String.format("%-16s %-10d %-11.2f %-11.2f\n",
                        item.getItem().getName(),
                        item.getQuantity(),
                        item.getItem().getPrice(),
                        item.getTotalPrice()));
            }
        }

        billDetails.append("\n");
        billDetails.append(String.format("%-39s %-15.2f\n", "Full Price:", bill.getTotalAmount()));
        billDetails.append(String.format("%-39s %-15.2f\n", "Discount:", bill.getDiscountAmount()));
        billDetails.append(String.format("%-39s %-15.2f\n", "Discounted Price:", bill.calculateFinalAmount()));
        billDetails.append(String.format("%-39s %-15.2f\n", "Tax:", bill.getTaxAmount()));
        billDetails.append(String.format("%-39s %-15.2f\n", "Final Price:", bill.getFinalPrice()));
        billDetails.append(String.format("%-39s %-15.2f\n", "Cash Tendered:", bill.getCashTendered()));
        billDetails.append(String.format("%-39s %-15.2f\n", "Change Given:", bill.getChangeGiven()));

        return billDetails.toString();
    }
}
