package com.gamingtournament;

import com.formdev.flatlaf.FlatDarkLaf;
import com.tournament.manager.ui.MainFrame;

import javax.swing.*;
import java.awt.*;

public class MainApp {

    public static void main(String[] args) {
        System.out.println("MainApp started");

        // Set up the futuristic look and feel globally
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            
            // Global UI Customizations
            UIManager.put("Button.arc", 20);            // Sleek rounded buttons
            UIManager.put("Component.arc", 15);         // Rounded input fields
            UIManager.put("ProgressBar.arc", 15);       // Rounded progress bars
            
            // Cyberpunk-esque Color Overrides
            UIManager.put("Panel.background", Color.decode("#0B0C10"));
            UIManager.put("ScrollBar.thumbColor", Color.decode("#1F2833"));
            UIManager.put("TabbedPane.selectedBackground", Color.decode("#1F2833"));
            UIManager.put("TabbedPane.selectedForeground", Color.decode("#66FCF1")); // Glowing Cyan
            UIManager.put("TabbedPane.underlineColor", Color.decode("#66FCF1"));
            
            // Typography
            Font techFont = new Font("Segoe UI", Font.PLAIN, 14);
            UIManager.put("defaultFont", techFont);

        } catch (Exception ex) {
            System.err.println("Failed to initialize modern FlatLaf theme.");
        }

        SwingUtilities.invokeLater(() -> {
            try {
                System.out.println("Creating MainFrame");

                MainFrame frame = new MainFrame();
                frame.setVisible(true);

                System.out.println("Frame should now be visible");

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}