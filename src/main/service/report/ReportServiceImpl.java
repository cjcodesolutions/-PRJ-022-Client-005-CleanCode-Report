package main.service.report;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import main.factory.*;
import main.reports.*;

public class ReportServiceImpl implements ReportService{
    private final ReportFactory reportFactory;

    public ReportServiceImpl(ReportFactory reportFactory) {
        this.reportFactory = reportFactory;
    }

    @Override
    public void handleReportGeneration(Scanner scanner) {
        showReportMenu();
        int choice = promptForReportMenuChoice(scanner);
        String dateStr = null;

        Report report = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        switch (choice) {
            case 1:
                dateStr = promptForDate(scanner, formatter);
                report = reportFactory.createReport("DailySales");
                ((DailySalesReport) report).setDate(dateStr);
                break;
            case 2:
                dateStr = promptForDate(scanner, formatter);
                report = reportFactory.createReport("ReshelvedItems");
                ((ReshelvedItemsReport) report).setDate(dateStr);
                break;
            case 3:
                report = reportFactory.createReport("ReorderStock");
                break;
            case 4:
                report = reportFactory.createReport("Stock");
                break;
            case 5:
                dateStr = promptForOptionalDate(scanner, formatter);
                report = reportFactory.createReport("Bill");
                if (dateStr != null) {
                    ((BillReport) report).setDate(dateStr);
                }
                break;
            case 6:
                System.out.println("Returning to main menu.");
                return;
            default:
                System.out.println("Invalid choice. Returning to main menu.");
                return;
        }

        if (report != null) {
            report.generateReport();
            report.displayReport();
        }
    }

    private void showReportMenu() {
        System.out.println("1. Daily Sales Report");
        System.out.println("2. Reshelved Items Report");
        System.out.println("3. Reorder Stock Report");
        System.out.println("4. Stock Report");
        System.out.println("5. Bill Report");
        System.out.println("6. Return to main menu");
        System.out.print("Enter your choice: ");
    }

    private int promptForReportMenuChoice(Scanner scanner) {
        int choice;
        while (true) {
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                if (choice >= 1 && choice <= 6) {
                    return choice;
                }
            } else {
                scanner.next(); // Clear invalid input
            }
            System.out.print("Invalid input. Please enter a number between 1 and 6: ");
        }
    }

    private String promptForDate(Scanner scanner, DateTimeFormatter formatter) {
        String dateStr;
        while (true) {
            System.out.print("Enter the date (yyyy-MM-dd): ");
            dateStr = scanner.nextLine();
            try {
                LocalDate.parse(dateStr, formatter);
                return dateStr;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please enter a valid date in the format yyyy-MM-dd.");
            }
        }
    }

    private String promptForOptionalDate(Scanner scanner, DateTimeFormatter formatter) {
        String dateStr;
        while (true) {
            System.out.print("Enter the date (yyyy-MM-dd) or leave empty to get all bills: ");
            dateStr = scanner.nextLine();
            if (dateStr.isEmpty()) {
                return null;
            }
            try {
                LocalDate.parse(dateStr, formatter);
                return dateStr;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please enter a valid date in the format yyyy-MM-dd.");
            }
        }
    }
}
