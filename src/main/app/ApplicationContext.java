package main.app;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import main.database.DatabaseConnection;
import main.domain.dao.*;
import main.scheduler.*;
import main.facade.*;
import main.factory.BillFactory;
import main.factory.TransactionFactory;
import main.objectPool.BillPool;
import main.objectPool.TransactionPool;
import main.factory.ReportFactory;
import main.observer.Observer;

public class ApplicationContext {
    public DatabaseConnection dbConnection;
    public Connection dbConnect;
    public ItemDAO itemDAO;
    public BillDAO billDAO;
    public StockDAO stockDAO;
    public ShelvesDAO shelvesDAO;
    public BillingFacade billingFacade;
    public ReportFacade reportFacade;
    public ReplenishShelves replenishShelves;

    // Factories
    public BillFactory billFactory;
    public TransactionFactory transactionFactory;
    public ReportFactory reportFactory;

    // Observer
    public Observer stockObserver;

    // Scheduler
    public ExpirationCheckScheduler expirationCheckScheduler;
    public EndOfDayShelfReplenisher endOfDayReplenisher;

    // Executor service
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    public ApplicationContext() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.dbConnect = dbConnection.getConnection();

        // DAOs
        this.itemDAO = new ItemDAOImpl(dbConnect);
        this.billDAO = new BillDAOImpl(dbConnect);
        this.stockDAO = new StockDAOImpl(dbConnect);
        this.shelvesDAO = new ShelvesDAOImpl(dbConnect);

        // Factories
        this.billFactory = new BillFactory(new BillPool());
        this.transactionFactory = new TransactionFactory(new TransactionPool());
        this.reportFactory = new ReportFactory(dbConnect, stockDAO);
    }

    // Shutdown the application
    public void shutdown() {
        try {
            if (dbConnect != null && !dbConnect.isClosed()) {
                dbConnect.close();
            }
            if (dbConnection != null) {
                dbConnection.closeConnection();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Shutdown scheduled tasks
        if (expirationCheckScheduler != null) {
            expirationCheckScheduler.shutdown();
        }
        if (endOfDayReplenisher != null) {
            endOfDayReplenisher.shutdown();
        }

        // Shutdown executor service
        executorService.shutdownNow();
    }
}
