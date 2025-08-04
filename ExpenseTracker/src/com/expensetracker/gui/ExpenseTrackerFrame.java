package com.expensetracker.gui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.expensetracker.manager.Expense;
import com.expensetracker.manager.ExpenseManager;

public class ExpenseTrackerFrame extends JFrame {
    // Define colors as constants
    private static final Color NUDE_COLOR = new Color(245, 245, 220);  // Beige nude
    private static final Color GOLD_COLOR = new Color(212, 175, 55);   // Metallic gold
    private static final Color TEXT_COLOR = new Color(70, 70, 70);     // Dark gray for text

    private final ExpenseManager expenseManager;  // Made final
    private JTextField amountField, descriptionField, dateField;
    private JComboBox<String> categoryBox;
    private JTable expenseTable;
    private DefaultTableModel tableModel;
    private JButton undoButton;  // Add at class level
    private JButton viewTrashButton;  // Add at class level

    public ExpenseTrackerFrame() {
        expenseManager = new ExpenseManager();
        setupFrame();
        setupComponents();
        setupTable();
        setupActionListeners();
    }

    private void setupFrame() {
        setTitle("Expense Tracker");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Set nude background for the main frame
        Container contentPane = getContentPane();
        contentPane.setBackground(NUDE_COLOR);
        ((JPanel)contentPane).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private void setupComponents() {
        // Input panel (NORTH)
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(GOLD_COLOR, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        inputPanel.setBackground(NUDE_COLOR);

        // Create and style labels
        JLabel[] labels = {
            new JLabel("Amount ($):"),
            new JLabel("Category:"),
            new JLabel("Description:"),
            new JLabel("Date (YYYY-MM-DD):")
        };
        for (JLabel label : labels) {
            label.setForeground(TEXT_COLOR);
        }

        // Create and style input fields
        amountField = new JTextField(10);
        descriptionField = new JTextField(20);
        dateField = new JTextField(10);
        categoryBox = new JComboBox<>(new String[]{"Food", "Transport", "Utilities", "Other"});

        // Add components to input panel
        inputPanel.add(labels[0]);
        inputPanel.add(amountField);
        inputPanel.add(labels[1]);
        inputPanel.add(categoryBox);
        inputPanel.add(labels[2]);
        inputPanel.add(descriptionField);
        inputPanel.add(labels[3]);
        inputPanel.add(dateField);

        // Button panel (SOUTH)
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(NUDE_COLOR);
        buttonPanel.setBorder(new LineBorder(GOLD_COLOR, 2));

        // Create and style buttons
        JButton[] buttons = {
            new JButton("Add Expense"),
            new JButton("Delete Selected"),
            new JButton("Clear Fields"),
            new JButton("Undo Delete"),
            new JButton("View Trash")
        };
        
        for (JButton button : buttons) {
            button.setBackground(GOLD_COLOR);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            buttonPanel.add(button);
        }

        // Store buttons that need listeners
        undoButton = buttons[3];
        viewTrashButton = buttons[4];
        undoButton.setEnabled(false);

        // Add panels to frame
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Setup button actions
        buttons[0].addActionListener(e -> addExpense());
        buttons[1].addActionListener(e -> deleteSelectedExpense());
        buttons[2].addActionListener(e -> clearFields());
        buttons[3].addActionListener(e -> undoDelete());
        buttons[4].addActionListener(e -> showTrash());
    }

    private void setupTable() {
        String[] columns = {"Amount", "Category", "Description", "Date"};
        tableModel = new DefaultTableModel(columns, 0);
        expenseTable = new JTable(tableModel);
        
        // Style the table
        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBackground(NUDE_COLOR);
        scrollPane.setBorder(new LineBorder(GOLD_COLOR, 2));
        
        // Keep table background white for readability
        expenseTable.setBackground(Color.WHITE);
        expenseTable.setGridColor(GOLD_COLOR);
        
        add(scrollPane, BorderLayout.CENTER);
    }

    private void setupActionListeners() {
        // Additional listeners can be added here if needed
    }

    private void addExpense() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            String category = (String) categoryBox.getSelectedItem();
            String description = descriptionField.getText();
            String date = dateField.getText();

            Expense expense = new Expense(amount, category, description, date);
            expenseManager.addExpense(expense);
            updateTable();
            clearFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid amount", 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow >= 0) {
            expenseManager.moveToTrash(selectedRow);  // Changed from removeExpense
            updateTable();
            undoButton.setEnabled(true);  // Enable undo after deletion
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select an expense to delete",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    private void undoDelete() {
        if (expenseManager.undoLastDelete()) {
            updateTable();
            undoButton.setEnabled(!expenseManager.isTrashEmpty());
            JOptionPane.showMessageDialog(this,
                "Last deleted expense restored",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showTrash() {
        TrashDialog dialog = new TrashDialog(this, expenseManager);
        dialog.setVisible(true);
    }

    private void clearFields() {
        amountField.setText("");
        descriptionField.setText("");
        dateField.setText("");
        categoryBox.setSelectedIndex(0);
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        for (Expense expense : expenseManager.getAllExpenses()) {
            Object[] row = {
                String.format("%.2f", expense.getAmount()),
                expense.getCategory(),
                expense.getDescription(),
                expense.getDate()
            };
            tableModel.addRow(row);
        }
    }

    // Add this method to allow TrashDialog to update the main table
    public void updateMainTable() {
        updateTable();
    }
}