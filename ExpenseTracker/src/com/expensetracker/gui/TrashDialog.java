package com.expensetracker.gui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.expensetracker.manager.Expense;
import com.expensetracker.manager.ExpenseManager;

/**
 * Dialog window showing deleted expenses with restore functionality
 */
public class TrashDialog extends JDialog {
    // Use same colors as main frame
    private static final Color NUDE_COLOR = new Color(245, 245, 220);
    private static final Color GOLD_COLOR = new Color(212, 175, 55);

    private final ExpenseManager expenseManager;
    private final JTable trashTable;
    private final DefaultTableModel tableModel;
    private final ExpenseTrackerFrame parentFrame;

    public TrashDialog(ExpenseTrackerFrame parent, ExpenseManager manager) {
        super(parent, "Trash", true);  // Modal dialog
        this.parentFrame = parent;
        this.expenseManager = manager;

        // Setup dialog with styling
        setSize(500, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Apply nude background
        Container contentPane = getContentPane();
        contentPane.setBackground(NUDE_COLOR);
        ((JPanel)contentPane).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create table with styling
        String[] columns = {"Amount", "Category", "Description", "Date"};
        tableModel = new DefaultTableModel(columns, 0);
        trashTable = new JTable(tableModel);
        
        // Style the table scroll pane
        JScrollPane scrollPane = new JScrollPane(trashTable);
        scrollPane.setBackground(NUDE_COLOR);
        scrollPane.setBorder(new LineBorder(GOLD_COLOR, 2));
        trashTable.setBackground(Color.WHITE);
        trashTable.setGridColor(GOLD_COLOR);
        
        add(scrollPane, BorderLayout.CENTER);

        // Create and style button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(NUDE_COLOR);
        buttonPanel.setBorder(new LineBorder(GOLD_COLOR, 2));

        // Create and style buttons
        JButton restoreButton = new JButton("Restore Selected");
        JButton closeButton = new JButton("Close");

        for (JButton button : new JButton[]{restoreButton, closeButton}) {
            button.setBackground(GOLD_COLOR);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.SOUTH);

        // Add button actions
        restoreButton.addActionListener(e -> restoreSelected());
        closeButton.addActionListener(e -> dispose());

        // Update table
        updateTrashTable();
    }

    private void restoreSelected() {
        int selectedRow = trashTable.getSelectedRow();
        if (selectedRow >= 0) {
            if (expenseManager.restoreFromTrash(selectedRow)) {
                updateTrashTable();
                parentFrame.updateMainTable();  // Update main window's table
                JOptionPane.showMessageDialog(this,
                    "Expense restored successfully",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select an expense to restore",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateTrashTable() {
        tableModel.setRowCount(0);
        for (Expense expense : expenseManager.getDeletedExpenses()) {
            Object[] row = {
                String.format("%.2f", expense.getAmount()),
                expense.getCategory(),
                expense.getDescription(),
                expense.getDate()
            };
            tableModel.addRow(row);
        }
    }
}