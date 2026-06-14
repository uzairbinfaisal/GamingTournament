package com.tournament.manager.ui;

import com.tournament.manager.core.TournamentManager;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final TournamentManager manager;
    private final CardLayout cardLayout;
    private final JPanel mainContentPanel;

    // EA FC 26 Theme Palette
    private final Color BG_DARK = Color.decode("#050505");
    private final Color BG_CARD = Color.decode("#111111");
    private final Color NEON_GREEN = Color.decode("#00FF33");
    private final Color TEXT_WHITE = Color.decode("#FFFFFF");

    public MainFrame() {
        // 1. Initialize the Core Engine
        manager = new TournamentManager();

        // 2. Setup the Main Window Properties
        setTitle("EA FC 26 | Tournament Manager");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        // 3. Create the Top Navigation Bar
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        navBar.setBackground(BG_CARD);
        navBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, NEON_GREEN));

        JLabel lblTitle = new JLabel("TOURNAMENT DASHBOARD");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(TEXT_WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));

        JButton btnRegister = createNavButton("1. REGISTRATION");
        JButton btnGroups = createNavButton("2. GROUP STAGE");
        JButton btnKnockouts = createNavButton("3. KNOCKOUT STAGE");
        JButton btnInfo = createNavButton("4. INFO & REWARDS"); // FIXED: Added 4th Button Definition

        navBar.add(lblTitle);
        navBar.add(btnRegister);
        navBar.add(btnGroups);
        navBar.add(btnKnockouts); 
        navBar.add(btnInfo); // FIXED: Added 4th Button to Top Visual Bar

        // 4. Setup the CardLayout Content Area
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(BG_DARK);

        // Instantiate panels
        RegistrationPanel registrationPanel = new RegistrationPanel(manager);
        GroupStagePanel groupStagePanel = new GroupStagePanel(manager);
        KnockoutPanel knockoutPanel = new KnockoutPanel(manager); 
        TournamentInfoPanel infoPanel = new TournamentInfoPanel(manager); // FIXED: Instantiated Info Panel Class

        // Add panels to the CardLayout stack list
        mainContentPanel.add(registrationPanel, "REGISTRATION");
        mainContentPanel.add(groupStagePanel, "GROUPS");
        mainContentPanel.add(knockoutPanel, "KNOCKOUTS");
        mainContentPanel.add(infoPanel, "INFO"); // FIXED: Linked Info UI to Screen Card Stack

        // 5. Wire up the Navigation Actions
        btnRegister.addActionListener(e -> {
            registrationPanel.refresh();
            cardLayout.show(mainContentPanel, "REGISTRATION");
        });

        btnGroups.addActionListener(e -> {
            cardLayout.show(mainContentPanel, "GROUPS");
        });

        btnKnockouts.addActionListener(e -> {
            knockoutPanel.refreshKnockoutMatches(); 
            cardLayout.show(mainContentPanel, "KNOCKOUTS");
        });

        // FIXED: Added Click Handler Event to switch over to the Info Layout
        btnInfo.addActionListener(e -> {
            infoPanel.refreshData(); // Pulls fresh data from backend framework
            cardLayout.show(mainContentPanel, "INFO");
        });

        // 6. Assemble Frame Viewports
        add(navBar, BorderLayout.NORTH);
        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.BLACK);
        btn.setBackground(NEON_GREEN);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(Color.decode("#00CC29"));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(NEON_GREEN);
            }
        });
        
        return btn;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Failed to initialize system look and feel.");
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}