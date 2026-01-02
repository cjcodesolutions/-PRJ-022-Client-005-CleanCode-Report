package main.facade;

import java.util.Scanner;

import main.service.billing.BillingService;
import main.service.report.ReportService;

public class ShoppingFacadeImpl implements BillingFacade, ReportFacade {
    private final BillingService billingService;
    private final ReportService reportService;

    public ShoppingFacadeImpl(BillingService billingService, ReportService reportService) {
        this.billingService = billingService;
        this.reportService = reportService;
    }

    @Override
    public void handleBilling(Scanner scanner) {
        billingService.handleBilling(scanner);
    }

    @Override
    public void handleReportGeneration(Scanner scanner) {
        reportService.handleReportGeneration(scanner);
    }
}
