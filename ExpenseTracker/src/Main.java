import javax.swing.SwingUtilities;

import com.expensetracker.gui.ExpenseTrackerFrame;

public class Main {
    public static void main(String[] args) {
        // Run the application on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            ExpenseTrackerFrame frame = new ExpenseTrackerFrame();
            frame.setVisible(true);
        });
    }
}
