package main.strategies.payment;

import java.text.DecimalFormat;

public class CashPaymentStrategyImpl implements PaymentStrategy {
    private double cashTendered;

    public CashPaymentStrategyImpl(double cashTendered) {
        this.cashTendered = cashTendered;
    }

    @Override
    public void pay(double amount) {
        DecimalFormat df = new DecimalFormat("#.00");
        double change = cashTendered - amount;
        System.out.println("Cash received: " + df.format(cashTendered));
        System.out.println("Total Amount: " + df.format(amount));
        System.out.println("Change to give back: " + df.format(change));
    }
}
