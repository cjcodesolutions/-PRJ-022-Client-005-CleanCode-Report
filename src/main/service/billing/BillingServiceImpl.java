package main.service.billing;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import main.domain.dao.*;
import main.domain.model.*;
import main.scheduler.ReplenishShelves;
import main.factory.*;
import main.command.*;
import main.decorators.TaxDecorator;
import main.strategies.discount.PercentageDiscountStrategy;
import main.strategies.payment.CashPaymentStrategyImpl;
import main.strategies.payment.PaymentStrategy;
import java.text.DecimalFormat;

public class BillingServiceImpl implements BillingService {
    private final BillFactory billFactory;
    private final BillDAO billDAO;
    private final StockDAO stockDAO;
    private final ShelvesDAO shelvesDAO;
    private final ReplenishShelves replenishShelves;
    private final ItemDAO itemDAO;
    private final TransactionFactory transactionFactory;

    public BillingServiceImpl(BillFactory billFactory, BillDAO billDAO, StockDAO stockDAO, ShelvesDAO shelvesDAO,
            ReplenishShelves replenishShelves, ItemDAO itemDAO, TransactionFactory transactionFactory) {
        this.billFactory = billFactory;
        this.billDAO = billDAO;
        this.stockDAO = stockDAO;
        this.shelvesDAO = shelvesDAO;
        this.replenishShelves = replenishShelves;
        this.itemDAO = itemDAO;
        this.transactionFactory = transactionFactory;
    }

    @Override
    public void handleBilling(Scanner scanner) {
        DecimalFormat df = new DecimalFormat("#.00");

        List<Transaction> transactions = handleUserInput(scanner);

        try {
            if (!transactions.isEmpty()) {
                Bill bill = billFactory.createBill();

                bill = new Bill.BillBuilder()
                        .withBillDate(new Date())
                        .build();

                processTransactions(bill, transactions);

                double discountRate = promptForDiscount(scanner);
                bill.setDiscountStrategy(new PercentageDiscountStrategy(discountRate));

                BillComponent finalBill = new TaxDecorator(bill, 5.0);

                double finalAmount = finalBill.calculateFinalAmount();
                System.out.println("Total Amount after discount and tax: " + df.format(finalAmount));

                // Use CashPaymentStrategy to handle payment
                double cashReceived = promptForCashReceived(scanner, finalAmount);
                PaymentStrategy paymentStrategy = new CashPaymentStrategyImpl(cashReceived);
                paymentStrategy.pay(finalAmount);

                bill.setCashTendered(cashReceived);
                bill.calculateFinalPriceAndChange(); // Calculate change given
                billDAO.saveBill(bill);

                System.out.println("-----------------------------------");
                System.out.println("SYOS Bill Details");
                System.out.println(bill.displayBill());
                System.out.println("--------------------------------------------------");

                billFactory.releaseBill(bill);
            } else {
                System.out.println("No items were entered. Transaction cancelled.");
            }
        } catch (Exception e) {
            System.out.println("An error occurred during billing: " + e.getMessage());
        }
    }

    public List<Transaction> handleUserInput(Scanner scanner) {
        List<Transaction> transactions = new ArrayList<>();
        Transaction currentTransaction = transactionFactory.createTransaction();
        System.out.println("-----------------------------------");
        System.out.println("Enter item codes to add to the transaction");
        System.out.println("Enter 'undo' to remove the last item added to the transaction");
        System.out.println("Enter 'redo' to re-add the last removed item to the transaction");
        System.out.println("Enter 'done' to finish the transaction");
        System.out.println("Enter 'exit' to cancel the transaction and return to the main menu");
        System.out.println("-----------------------------------");
        while (true) {
            System.out.print("Enter item code: ");
            String input = scanner.nextLine();
            if ("done".equalsIgnoreCase(input)) {
                if (currentTransaction != null && !currentTransaction.getItems().isEmpty()) {
                    transactions.add(currentTransaction);
                }
                break;
            } else if ("undo".equalsIgnoreCase(input)) {
                if (currentTransaction != null && !currentTransaction.getItems().isEmpty()) {
                    currentTransaction.undoLastCommand();
                    System.out.println("Last item removed from transaction.");
                } else {
                    System.out.println("No item to remove.");
                }
                continue;
            } else if ("redo".equalsIgnoreCase(input)) {
                if (!currentTransaction.getRedoStack().isEmpty()) {
                    currentTransaction.redoLastCommand();
                    System.out.println("Last item re-added to transaction.");
                } else {
                    System.out.println("No item to redo.");
                }
                continue;
            } else if ("exit".equalsIgnoreCase(input)) {
                return new ArrayList<>();
            }

            if (currentTransaction == null || currentTransaction.getItems().isEmpty()) {
                currentTransaction = transactionFactory.createTransaction();
            }

            Item item = itemDAO.findItemByCode(input);
            if (item != null) {
                System.out.println("Item found: " + item.getName() + " - " + item.getPrice());
                int quantity = promptForPositiveInteger(scanner, "Enter quantity: ");
                int availableQuantity = stockDAO.getTotalAvailableQuantity(input);
                if (quantity <= availableQuantity) {
                    Command addItemCmd = new AddItemCommand(currentTransaction, item, quantity);
                    currentTransaction.executeCommand(addItemCmd);
                } else {
                    System.out.println(
                            "Requested quantity exceeds available stock. Only " + availableQuantity + " available.");
                }
            } else {
                System.out.println("Item not found.");
            }
        }

        return transactions;
    }

    private int promptForPositiveInteger(Scanner scanner, String message) {
        int quantity = 0;
        do {
            System.out.print(message);
            while (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a numerical value.");
                scanner.next(); // Clear the invalid input
            }
            quantity = scanner.nextInt();
            if (quantity > 0) {
                break;
            }
            System.out.println("Please enter a positive integer.");
        } while (true);
        scanner.nextLine();
        return quantity;
    }

    public double promptForDiscount(Scanner scanner) {
        double discountRate;
        do {
            System.out.print("Enter discount percentage: ");
            while (!scanner.hasNextDouble()) {
                System.out.println("Invalid input. Please enter a numerical value.");
                scanner.next(); // Clear the invalid input
            }
            discountRate = scanner.nextDouble();
            if (discountRate >= 0 && discountRate <= 100) {
                break;
            }
            System.out.println("Invalid discount rate. Please enter a value between 0 and 100.");
        } while (true);
        scanner.nextLine();
        return discountRate;
    }

    public double promptForCashReceived(Scanner scanner, double finalAmount) {
        double cashReceived;
        do {
            System.out.print("Enter cash tendered: ");
            while (!scanner.hasNextDouble()) {
                System.out.println("Invalid input. Please enter a numerical value.");
                scanner.next();
            }
            cashReceived = scanner.nextDouble();
            if (cashReceived >= finalAmount) {
                break;
            }
            System.out.println(
                    "Insufficient amount received. Please enter an amount greater than or equal to the total amount.");
        } while (true);
        scanner.nextLine(); // Consume newline left-over
        return cashReceived;
    }

    public Bill processTransactions(Bill bill, List<Transaction> transactions) {

        for (Transaction transaction : transactions) {
            bill.addTransaction(transaction);

            for (Transaction.TransactionItem item : transaction.getItemQuantities()) {
                shelvesDAO.updateShelfQuantityAndRemoveIfZero(
                        item.getItem().getCode(),
                        item.getQuantity());
                replenishShelves.replenishShelves(item.getItem().getCode());
            }
        }

        return bill;
    }
}
