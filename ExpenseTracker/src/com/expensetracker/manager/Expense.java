package com.expensetracker.manager;

/**
 * Represents an expense with amount, category, description and date
 */
public class Expense {
    private final double amount;
    private final String category;
    private final String description;
    private final String date;

    /**
     * Creates a new Expense with the specified details
     */
    public Expense(double amount, String category, String description, String date) {
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    // Getter methods
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getDate() { return date; }

    @Override
    public String toString() {
        return String.format("Expense: $%.2f - %s - %s (%s)", 
            amount, category, description, date);
    }
}