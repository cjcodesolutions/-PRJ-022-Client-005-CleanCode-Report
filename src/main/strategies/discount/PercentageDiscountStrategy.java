package main.strategies.discount;

public class PercentageDiscountStrategy implements DiscountStrategy {
    private double discountPercentage;

    public PercentageDiscountStrategy(double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    @Override
    public double applyDiscount(double totalAmount) {
        return totalAmount * (1 - discountPercentage / 100);
    }
}

