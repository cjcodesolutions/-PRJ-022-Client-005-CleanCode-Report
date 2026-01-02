package main.decorators;

import main.domain.model.BillComponent;

public class TaxDecorator implements BillComponent {
    private BillComponent wrappedBill;
    private double taxRate;

    public TaxDecorator(BillComponent billComponent, double taxRate) {
        this.wrappedBill = billComponent;
        this.taxRate = taxRate;
    }

    @Override
    public double calculateFinalAmount() {
        double baseAmount = wrappedBill.calculateFinalAmount();
        return baseAmount * (1 + taxRate / 100);
    }
}

