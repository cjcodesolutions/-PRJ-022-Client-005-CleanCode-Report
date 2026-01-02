package main.app;

import main.observer.StockReplenishmentObserver;
import static main.app.ApplicationConstants.*;

import main.scheduler.DatabaseReshelvingEventLogger;
import main.scheduler.EndOfDayShelfReplenisher;
import main.scheduler.ExpirationCheckScheduler;
import main.scheduler.ExpirationCheckTask;
import main.scheduler.ReplenishShelvesImpl;
import main.scheduler.ReshelvingEventLogger;
import main.service.billing.BillingService;
import main.service.billing.BillingServiceImpl;
import main.service.report.ReportService;
import main.service.report.ReportServiceImpl;
import main.facade.ShoppingFacadeImpl;

public class ApplicationInitializer {
    private final ApplicationContext context;

    public ApplicationInitializer(ApplicationContext context) {
        this.context = context;
    }

    public void initialize() {
        ReshelvingEventLogger reshelvingEventLogger = new DatabaseReshelvingEventLogger(context.dbConnect);

        context.replenishShelves = new ReplenishShelvesImpl(context.stockDAO, context.shelvesDAO,
                reshelvingEventLogger, LOW_SHELF_THRESHOLD, REPLENISHMENT_AMOUNT, REORDER_THRESHOLD);

        context.stockObserver = new StockReplenishmentObserver(context.replenishShelves, LOW_SHELF_THRESHOLD);
        context.stockDAO.addObserver(context.stockObserver);

        ExpirationCheckTask expirationCheckTask = new ExpirationCheckTask(context.stockDAO, context.shelvesDAO);
        context.expirationCheckScheduler = new ExpirationCheckScheduler();
        context.expirationCheckScheduler.scheduleDailyExpirationCheck(expirationCheckTask, EXPIRATION_CHECK_HOUR,
                EXPIRATION_CHECK_MINUTE);

        context.endOfDayReplenisher = new EndOfDayShelfReplenisher(context.replenishShelves);
        context.endOfDayReplenisher.scheduleEndOfDayReplenishment(REPLENISHMENT_HOUR, REPLENISHMENT_MINUTE);

        // Initialize services
        BillingService billingService = new BillingServiceImpl(context.billFactory, context.billDAO, context.stockDAO,
                context.shelvesDAO, context.replenishShelves, context.itemDAO, context.transactionFactory);
        ReportService reportService = new ReportServiceImpl(context.reportFactory);

        // Initialize the facade with the services
        ShoppingFacadeImpl shoppingFacade = new ShoppingFacadeImpl(billingService, reportService);
        context.billingFacade = shoppingFacade;
        context.reportFacade = shoppingFacade;
    }
}
