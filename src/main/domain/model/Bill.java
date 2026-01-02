package main.domain.model;

import java.util.Date;
import java.util.List;

import main.domain.util.BillFormatter;
import main.domain.util.DiscountCalculator;
import main.domain.util.TaxCalculator;
import main.strategies.discount.DiscountStrategy;

public class Bill implements BillComponent {
    private int billId;
    private double totalAmount;
    private double cashTendered;
    private double changeGiven;
    private Date billDate;
    private double discountAmount;
    private double taxAmount;
    private double finalPrice;

    private DiscountCalculator discountCalculator;
    private TaxCalculator taxCalculator;
    private TransactionManager transactionManager;

    private Bill(BillBuilder builder) {
        this.billId = builder.billId;
        this.totalAmount = builder.totalAmount;
        this.cashTendered = builder.cashTendered;
        this.changeGiven = builder.changeGiven;
        this.billDate = builder.billDate;
        this.discountAmount = builder.discountAmount;
        this.taxAmount = builder.taxAmount;
        this.finalPrice = builder.finalPrice;
        this.discountCalculator = builder.discountCalculator != null ? builder.discountCalculator
                : new DiscountCalculator(amount -> amount);
        this.taxCalculator = builder.taxCalculator != null ? builder.taxCalculator : new TaxCalculator(5);
        this.transactionManager = builder.transactionManager != null ? builder.transactionManager
                : new TransactionManager();
    }

    public static class BillBuilder {
        private int billId;
        private double totalAmount;
        private double cashTendered;
        private double changeGiven;
        private Date billDate = new Date();
        private double discountAmount;
        private double taxAmount;
        private double finalPrice;
        private DiscountCalculator discountCalculator;
        private TaxCalculator taxCalculator;
        private TransactionManager transactionManager;

        public BillBuilder withBillId(int billId) {
            this.billId = billId;
            return this;
        }

        public BillBuilder withTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public BillBuilder withCashTendered(double cashTendered) {
            this.cashTendered = cashTendered;
            return this;
        }

        public BillBuilder withBillDate(Date billDate) {
            this.billDate = billDate;
            return this;
        }

        public BillBuilder withDiscountAmount(double discountAmount) {
            this.discountAmount = discountAmount;
            return this;
        }

        public BillBuilder withTaxAmount(double taxAmount) {
            this.taxAmount = taxAmount;
            return this;
        }

        public BillBuilder withFinalPrice(double finalPrice) {
            this.finalPrice = finalPrice;
            return this;
        }

        public BillBuilder withChangeGiven(double changeGiven) {
            this.changeGiven = changeGiven;
            return this;
        }

        public BillBuilder withDiscountCalculator(DiscountCalculator discountCalculator) {
            this.discountCalculator = discountCalculator;
            return this;
        }

        public BillBuilder withTaxCalculator(TaxCalculator taxCalculator) {
            this.taxCalculator = taxCalculator;
            return this;
        }

        public BillBuilder withTransactionManager(TransactionManager transactionManager) {
            this.transactionManager = transactionManager;
            return this;
        }

        public Bill build() {
            return new Bill(this);
        }
    }

    public void clear() {
        this.billId = 0;
        this.totalAmount = 0.0;
        this.cashTendered = 0.0;
        this.changeGiven = 0.0;
        this.billDate = new Date();
        this.discountAmount = 0.0;
        this.taxAmount = 0.0;
        this.finalPrice = 0.0;
        this.transactionManager.clear();
    }

    // Getters
    public int getBillId() {
        return billId;
    }

    public List<Transaction> getTransactions() {
        return transactionManager.getTransactions();
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getCashTendered() {
        return cashTendered;
    }

    public double getChangeGiven() {
        return changeGiven;
    }

    public Date getBillDate() {
        return billDate;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getFinalPrice() {
        return finalPrice;
    }

    public DiscountStrategy getDiscountStrategy() {
        return discountCalculator.getDiscountStrategy();
    }

    public void setDiscountStrategy(DiscountStrategy discountStrategy) {
        discountCalculator.setDiscountStrategy(discountStrategy);
    }

    public void addTransaction(Transaction transaction) {
        transactionManager.addTransaction(transaction);
        updateTotalAmount();
    }

    private void updateTotalAmount() {
        totalAmount = transactionManager.getTransactions().stream()
                .mapToDouble(Transaction::getTotalPrice)
                .sum();
    }

    @Override
    public double calculateFinalAmount() {
        return discountCalculator.applyDiscount(totalAmount);
    }

    public double calculateFinalAmountWithTax() {
        return taxCalculator.calculateTax(calculateFinalAmount());
    }

    public void calculateFinalPriceAndChange() {
        double finalAmountWithoutTax = calculateFinalAmount();
        this.discountAmount = totalAmount - finalAmountWithoutTax;
        this.taxAmount = calculateFinalAmountWithTax() - finalAmountWithoutTax;

        // Final price includes tax
        this.finalPrice = finalAmountWithoutTax + taxAmount;

        this.changeGiven = cashTendered - finalPrice;
    }

    public void setCashTendered(double cashTendered) {
        this.cashTendered = cashTendered;
        calculateFinalPriceAndChange();
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public String displayBill() {
        return BillFormatter.format(this);
    }
}
