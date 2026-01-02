package main.app;

import java.util.Scanner;

public class UserInteraction {
    private final ApplicationContext context;
    private final Scanner scanner;

    public UserInteraction(ApplicationContext context) {
        this.context = context;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            showMenu();

            int choice = getUserChoice();

            switch (choice) {
                case 1:
                    context.billingFacade.handleBilling(scanner);
                    break;
                case 2:
                    context.reportFacade.handleReportGeneration(scanner);
                    break;
                case 3:
                    exit();
                    return;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 3.");
            }
        }
    }

    private void showMenu() {
        System.out.println();
        System.out.println("Welcome to SYOS Shopping System");
        System.out.println("1. Bill items");
        System.out.println("2. Generate Report");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
    }

    private int getUserChoice() {
        if (!scanner.hasNextInt()) {
            scanner.next(); // Clear invalid input
            return -1;
        }

        int choice = scanner.nextInt();
        scanner.nextLine();
        return choice;
    }

    private void exit() {
        System.out.println("Exiting...");
        context.shutdown();
        scanner.close();
        //System.exit(0);
    }
}
