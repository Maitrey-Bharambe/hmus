package hmus;

import hmus.ui.MainWindow;
import javax.swing.*;

/**
 * HMUS — Hybrid Memory Universe Simulator
 * Launch point for the refined and modernized application.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // We keep system look and feel for native dialogs, 
                // while our main UI uses custom Theme colors.
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Fallback
            }
            new MainWindow();
        });
    }
}
