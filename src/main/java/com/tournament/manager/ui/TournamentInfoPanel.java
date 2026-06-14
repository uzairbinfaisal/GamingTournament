package com.tournament.manager.ui;

import com.tournament.manager.core.TournamentManager;
import com.tournament.manager.models.RegisteredPlayer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TournamentInfoPanel extends JPanel {

    private final TournamentManager manager;
    private final JPanel championCard;
    private final JLabel lblChampName;
    private final JLabel lblRunnerUpName;
    private final JLabel lblThirdPlaceName;
    private final JLabel lblTrophyImage;

    // EA FC 26 Theme Palette
    private final Color BG_DARK = Color.decode("#050505");
    private final Color BG_CARD = Color.decode("#111111");
    private final Color NEON_GREEN = Color.decode("#00FF33");
    private final Color TEXT_WHITE = Color.decode("#FFFFFF");
    private final Color TEXT_GRAY = Color.decode("#AAAAAA");

    public TournamentInfoPanel(TournamentManager manager) {
        this.manager = manager;
        
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // --- LEFT COLUMN: Champion ---
        championCard = new JPanel(new GridBagLayout());
        championCard.setBackground(BG_CARD);
        championCard.setBorder(BorderFactory.createLineBorder(Color.decode("#222222"), 2));
        
        lblTrophyImage = new JLabel();
        loadTrophyImage();
        
        lblChampName = new JLabel("TBD", SwingConstants.CENTER);
        lblChampName.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblChampName.setForeground(NEON_GREEN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; championCard.add(lblTrophyImage, gbc);
        gbc.gridy = 1; championCard.add(new JLabel(" "), gbc); // Spacer
        gbc.gridy = 2; championCard.add(new JLabel("TOURNAMENT CHAMPION"), gbc);
        gbc.gridy = 3; championCard.add(lblChampName, gbc);

        // --- RIGHT COLUMN: Prize Pool ---
        lblRunnerUpName = new JLabel("TBD");
        lblThirdPlaceName = new JLabel("TBD");

        JPanel prizeCard = new JPanel(new GridLayout(3, 1, 0, 10));
        prizeCard.setBackground(BG_DARK);
        
        prizeCard.add(createPrizeRow("1st Place (Champion)", "RS. 50,000", lblChampName));
        prizeCard.add(createPrizeRow("2nd Place (Runner-Up)", "RS. 25,000", lblRunnerUpName));
        prizeCard.add(createPrizeRow("3rd Place (Semifinalists)", "RS. 10,000", lblThirdPlaceName));

        add(championCard, BorderLayout.CENTER);
        add(prizeCard, BorderLayout.EAST);
        
        refreshData();
    }

    private JPanel createPrizeRow(String title, String amount, JLabel nameLabel) {
        JPanel row = new JPanel(new BorderLayout(20, 0));
        row.setBackground(BG_CARD);
        row.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(BG_CARD);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(TEXT_WHITE);
        textPanel.add(lblTitle);
        nameLabel.setForeground(NEON_GREEN);
        textPanel.add(nameLabel);
        
        JLabel lblAmt = new JLabel(amount);
        lblAmt.setForeground(NEON_GREEN);
        lblAmt.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        row.add(textPanel, BorderLayout.WEST);
        row.add(lblAmt, BorderLayout.EAST);
        return row;
    }

    private void loadTrophyImage() {
        try {
            java.net.URL imgURL = getClass().getResource("/images/images (1).jpg");
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image scaled = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                lblTrophyImage.setIcon(new ImageIcon(scaled));
            }
        } catch (Exception e) {
            lblTrophyImage.setText("🏆");
        }
    }

    public void refreshData() {
        RegisteredPlayer champion = manager.getWinner();
        RegisteredPlayer runnerUp = manager.getRunnerUp();
        List<RegisteredPlayer> semis = manager.getThirdPlaceWinners();

        if (champion != null) {
            lblChampName.setText(champion.getName().toUpperCase());
            lblRunnerUpName.setText(runnerUp != null ? runnerUp.getName() : "TBD");
            lblThirdPlaceName.setText(!semis.isEmpty() ? 
                semis.get(0).getName() + " & " + (semis.size() > 1 ? semis.get(1).getName() : "") : "TBD");
        }
    }
}