package com.expensetracker.manager;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages a list of expenses and deleted expenses (trash)
 */
public class ExpenseManager {
    private final List<Expense> expenses;
    private final List<Expense> deletedExpenses;  // Trash list

    public ExpenseManager() {
        expenses = new ArrayList<>();
        deletedExpenses = new ArrayList<>();
    }

    /**
     * Adds a new expense to the list
     */
    public void addExpense(Expense expense) {
        expenses.add(expense);
    }

    /**
     * Moves an expense to the trash instead of permanent deletion
     */
    public void moveToTrash(int index) {
        if (index >= 0 && index < expenses.size()) {
            Expense expense = expenses.remove(index);
            deletedExpenses.add(expense);
        }
    }

    /**
     * Restores the most recently deleted expense
     * @return true if an expense was restored, false if trash is empty
     */
    public boolean undoLastDelete() {
        if (!deletedExpenses.isEmpty()) {
            Expense expense = deletedExpenses.remove(deletedExpenses.size() - 1);
            expenses.add(expense);
            return true;
        }
        return false;
    }

    /**
     * Restores a specific expense from trash
     * @return true if expense was restored, false if index invalid
     */
    public boolean restoreFromTrash(int index) {
        if (index >= 0 && index < deletedExpenses.size()) {
            Expense expense = deletedExpenses.remove(index);
            expenses.add(expense);
            return true;
        }
        return false;
    }

    /**
     * Returns the list of all active expenses
     */
    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    /**
     * Returns the list of all deleted expenses
     */
    public List<Expense> getDeletedExpenses() {
        return new ArrayList<>(deletedExpenses);
    }

    /**
     * Checks if the trash is empty
     */
    public boolean isTrashEmpty() {
        return deletedExpenses.isEmpty();
    }
}