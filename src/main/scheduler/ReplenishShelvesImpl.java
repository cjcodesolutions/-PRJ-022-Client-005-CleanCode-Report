package main.scheduler;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import main.domain.dao.ShelvesDAO;
import main.domain.dao.StockDAO;
import main.domain.model.ItemStock;
import main.domain.model.Shelf;

import java.sql.Date;

public class ReplenishShelvesImpl implements ReplenishShelves {
    private final StockDAO stockDAO;
    private final ShelvesDAO shelvesDAO;
    private final ReshelvingEventLogger reshelvingEventLogger;
    private final Map<String, Integer> shelfQuantityCache = new HashMap<>();
    private final int minShelfQuantity;
    private final int maxShelfCapacity;
    private final int endOfDayShelfQuantity;

    public ReplenishShelvesImpl(StockDAO stockDAO, ShelvesDAO shelvesDAO,
            ReshelvingEventLogger reshelvingEventLogger, int minQty, int maxCapacity, int endOfDayQty) {
        this.stockDAO = stockDAO;
        this.shelvesDAO = shelvesDAO;
        this.reshelvingEventLogger = reshelvingEventLogger;
        this.minShelfQuantity = minQty;
        this.maxShelfCapacity = maxCapacity;
        this.endOfDayShelfQuantity = endOfDayQty;
    }

    @Override
    public void replenishShelves(String itemCode) {
        // Always fetch the latest shelf quantity from the database
        List<Shelf> shelves = shelvesDAO.findShelvesByItemCode(itemCode);
        int currentQuantity = shelves.stream().mapToInt(Shelf::getQuantity).sum();

        if (currentQuantity < minShelfQuantity) {
            performReplenishment(itemCode, currentQuantity, maxShelfCapacity);
        }
    }

    private void performReplenishment(String itemCode, int currentQuantity, int targetQuantity) {
        List<ItemStock> stocks = stockDAO.findStockByItemCode(itemCode);
        if (stocks == null || stocks.isEmpty()) {
            System.out.println("No stocks found for item code: " + itemCode);
            return;
        }
        stocks.sort(Comparator.comparing(ItemStock::getStockExpiryDate)
                .thenComparing(ItemStock::getStockDateOfPurchase));

        int neededQuantity = Math.min(maxShelfCapacity - currentQuantity, targetQuantity - currentQuantity);

        for (ItemStock stock : stocks) {
            if (neededQuantity <= 0)
                break;

            int quantityToMove = Math.min(neededQuantity, stock.getQuantity());
            Date currentDate = new Date(System.currentTimeMillis());

            Shelf existingShelf = shelvesDAO.findShelfByItemCodeAndExpiryDate(itemCode,
                    stock.getStockExpiryDate());
            if (existingShelf != null) {
                existingShelf.setQuantity(existingShelf.getQuantity() + quantityToMove);
                existingShelf.setMovedDate(currentDate);
                shelvesDAO.updateShelf(existingShelf);
            } else {
                Shelf newShelf = new Shelf(itemCode, quantityToMove, currentDate, stock.getStockExpiryDate());
                shelvesDAO.addShelf(newShelf);
            }

            stockDAO.updateStockQuantity(stock.getItemStockID(), stock.getQuantity() - quantityToMove);
            neededQuantity -= quantityToMove;

            // Update the shelfQuantityCache
            shelfQuantityCache.put(itemCode, shelfQuantityCache.getOrDefault(itemCode, 0) + quantityToMove);

            // Log the reshelving event
            reshelvingEventLogger.logReshelvingEvent(itemCode, quantityToMove);
        }
    }

    public void endOfDayReplenishment() {
        List<String> itemCodes = shelvesDAO.getAllItemCodes();
        if (itemCodes == null || itemCodes.isEmpty()) {
            System.out.println("No item codes found for end of day replenishment.");
            return;
        }
        System.out.println();
        System.out.println("End of day replenishment for " + itemCodes.size() + " items");
        for (String itemCode : itemCodes) {
            List<Shelf> shelves = shelvesDAO.findShelvesByItemCode(itemCode);
            int currentQuantity = (shelves == null || shelves.isEmpty()) ? 0
                    : shelves.stream().mapToInt(Shelf::getQuantity).sum();
            shelfQuantityCache.put(itemCode, currentQuantity);
            performReplenishment(itemCode, currentQuantity, endOfDayShelfQuantity);
            reshelvingEventLogger.logReshelvingEvent(itemCode, endOfDayShelfQuantity - currentQuantity);
        }
    }
}
