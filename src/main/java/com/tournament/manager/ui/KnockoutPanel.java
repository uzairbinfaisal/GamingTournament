package com.tournament.manager.ui;

import com.tournament.manager.core.TournamentManager;
import com.tournament.manager.models.Match;
import com.tournament.manager.models.RegisteredPlayer;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KnockoutPanel extends JPanel {

    private final TournamentManager manager;
    private final JPanel bracketContainer;
    private final JLabel lblWinnerChamp;

    // EA FC 26 Theme Design System Palette
    private final Color BG_DARK = Color.decode("#050505");
    private final Color BG_CARD = Color.decode("#111111");
    private final Color NEON_GREEN = Color.decode("#00FF33");
    private final Color TEXT_WHITE = Color.decode("#FFFFFF");
    private final Color TEXT_GRAY = Color.decode("#555555");

    private final String[] ROUND_KEYS = {
            "Round of 32", 
            "Round of 16", 
            "Quarter Finals", 
            "Semi Finals", 
            "Final"
    };

    public KnockoutPanel(TournamentManager manager) {
        this.manager = manager;

        setLayout(new BorderLayout(20, 20));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // MASTER TOP CONTROL BAR INTERFACE
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlBar.setBackground(BG_CARD);
        controlBar.setBorder(BorderFactory.createLineBorder(Color.decode("#222222"), 1));

        JButton btnSimulateNext = new JButton("⚡ SIMULATE ACTIVE ROUND");
        stylePrimaryButton(btnSimulateNext);
        btnSimulateNext.addActionListener(e -> simulateActiveRoundPoints());

        JButton btnAdvanceNext = new JButton("➡️ ADVANCE WINNERS");
        styleSecondaryButton(btnAdvanceNext);
        btnAdvanceNext.addActionListener(e -> propagateTournamentTree());

        controlBar.add(btnSimulateNext);
        controlBar.add(btnAdvanceNext);

        // HORIZONTAL SCROLLABLE BRACKET CANVAS CONTAINER
        bracketContainer = new JPanel(new GridBagLayout());
        bracketContainer.setBackground(BG_DARK);

        JScrollPane horizontalScroll = new JScrollPane(bracketContainer);
        horizontalScroll.setBorder(null);
        horizontalScroll.setBackground(BG_DARK);
        horizontalScroll.getViewport().setBackground(BG_DARK);
        horizontalScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        horizontalScroll.getHorizontalScrollBar().setUnitIncrement(25);

        // CROWN CHAMPION BANNER DISPLAY FOOTER NODE
        lblWinnerChamp = new JLabel("", SwingConstants.CENTER);
        lblWinnerChamp.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblWinnerChamp.setForeground(Color.BLACK);
        lblWinnerChamp.setBackground(NEON_GREEN);
        lblWinnerChamp.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        lblWinnerChamp.setOpaque(false);

        add(controlBar, BorderLayout.NORTH);
        add(horizontalScroll, BorderLayout.CENTER);
        add(lblWinnerChamp, BorderLayout.SOUTH);

        refreshKnockoutMatches();
    }

    public void refreshKnockoutMatches() {
        bracketContainer.removeAll();
        Map<String, List<Match>> knockoutMap = manager.getKnockoutMatches();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 15, 0, 15);

        // Safety fallback check: If user skipped group step completely
        if (knockoutMap.isEmpty() && !manager.getRound32Players().isEmpty()) {
            manager.buildRoundOf32();
        }

        // Generate columns sequentially side by side
        int totalExpectedMatches = 16; 
        for (int i = 0; i < ROUND_KEYS.length; i++) {
            String roundKey = ROUND_KEYS[i];
            List<Match> roundMatches = knockoutMap.get(roundKey);

            gbc.gridx = i;
            JPanel columnPanel = createRoundColumn(roundKey, roundMatches, totalExpectedMatches);
            bracketContainer.add(columnPanel, gbc);

            totalExpectedMatches /= 2; // Each round slashes match count by half
        }

        checkChampionStatus();
        bracketContainer.revalidate();
        bracketContainer.repaint();
    }

    private JPanel createRoundColumn(String roundTitle, List<Match> matches, int expectedCount) {
        JPanel column = new JPanel(new GridBagLayout());
        column.setBackground(BG_DARK);
        column.setMinimumSize(new Dimension(240, 600));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Round Header Column Label Node
        JLabel lblHeader = new JLabel(roundTitle.toUpperCase(), SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHeader.setForeground(NEON_GREEN);
        lblHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.decode("#222222")));
        
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        column.add(lblHeader, gbc);

        // Add flexible top-glue to help center components vertically like a tree branch
        gbc.gridy = 1;
        gbc.weighty = 1.0;
        column.add(Box.createVerticalGlue(), gbc);

        int gridRowTracker = 2;
        for (int i = 0; i < expectedCount; i++) {
            JPanel matchCard;
            if (matches != null && i < matches.size()) {
                matchCard = buildVisualMatchNodeCard(matches.get(i), i + 1);
            } else {
                matchCard = buildPlaceholderNodeCard(i + 1);
            }

            gbc.gridy = gridRowTracker++;
            gbc.weighty = 0.0;
            gbc.insets = new Insets(12, 0, 12, 0); // Natural padding acts as branch connectors
            column.add(matchCard, gbc);

            // Inner structural spacer node expansion
            gbc.gridy = gridRowTracker++;
            gbc.weighty = 1.0;
            column.add(Box.createVerticalGlue(), gbc);
        }

        return column;
    }

    private JPanel buildVisualMatchNodeCard(Match m, int index) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(BG_CARD);
        card.setPreferredSize(new Dimension(230, 65));
        card.setBorder(BorderFactory.createLineBorder(Color.decode("#252525"), 1));

        String score1 = m.getGoals1() == -1 ? "-" : String.valueOf(m.getGoals1());
        String score2 = m.getGoals2() == -1 ? "-" : String.valueOf(m.getGoals2());

        // Player A Row Element
        JPanel rowA = new JPanel(new BorderLayout(5, 0));
        rowA.setBackground(BG_CARD);
        rowA.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        JLabel lblP1 = new JLabel(m.getPlayer1().getName());
        lblP1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblP1.setForeground(TEXT_WHITE);
        JLabel lblS1 = new JLabel(score1, SwingConstants.CENTER);
        lblS1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblS1.setForeground(m.getGoals1() != -1 ? NEON_GREEN : TEXT_WHITE);
        rowA.add(lblP1, BorderLayout.CENTER);
        rowA.add(lblS1, BorderLayout.EAST);

        // Player B Row Element
        JPanel rowB = new JPanel(new BorderLayout(5, 0));
        rowB.setBackground(BG_CARD);
        rowB.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        JLabel lblP2 = new JLabel(m.getPlayer2().getName());
        lblP2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblP2.setForeground(TEXT_WHITE);
        JLabel lblS2 = new JLabel(score2, SwingConstants.CENTER);
        lblS2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblS2.setForeground(m.getGoals2() != -1 ? NEON_GREEN : TEXT_WHITE);
        rowB.add(lblP2, BorderLayout.CENTER);
        rowB.add(lblS2, BorderLayout.EAST);

        // Bold text highlights the winning player node automatically
        if (m.getGoals1() != -1 && m.getGoals2() != -1) {
            if (m.getGoals1() > m.getGoals2()) {
                lblP1.setForeground(NEON_GREEN);
                lblP2.setForeground(Color.decode("#666666"));
            } else {
                lblP2.setForeground(NEON_GREEN);
                lblP1.setForeground(Color.decode("#666666"));
            }
        }

        card.add(rowA);
        card.add(rowB);
        return card;
    }

    private JPanel buildPlaceholderNodeCard(int index) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.decode("#090909"));
        card.setPreferredSize(new Dimension(230, 65));
        card.setBorder(BorderFactory.createLineBorder(Color.decode("#181818"), 1));

        JLabel p1 = new JLabel(" TBD", SwingConstants.LEFT);
        p1.setForeground(TEXT_GRAY);
        p1.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        
        JLabel p2 = new JLabel(" TBD", SwingConstants.LEFT);
        p2.setForeground(TEXT_GRAY);
        p2.setFont(new Font("Segoe UI", Font.ITALIC, 11));

        card.add(p1);
        card.add(p2);
        return card;
    }

    private void simulateActiveRoundPoints() {
        String activeRound = manager.getCurrentActiveRound();
        if (activeRound == null) {
            // Check if final round was built but unplayed
            List<Match> finalMatch = manager.getKnockoutMatches().get("Final");
            if (finalMatch != null && finalMatch.get(0).getGoals1() == -1) {
                activeRound = "Final";
            } else {
                JOptionPane.showMessageDialog(this, "Tournament is complete or no rounds are active!", "Execution Halting", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        manager.autofillRound(activeRound);
        refreshKnockoutMatches();
    }

    private void propagateTournamentTree() {
        String readyRound = manager.getRoundReadyForAdvancement();
        if (readyRound == null) {
            // Check if final match has score but champion needs drawing update
            if (manager.getWinner() != null) {
                checkChampionStatus();
                return;
            }
            JOptionPane.showMessageDialog(this, "Simulate all current match boxes before propagating!", "Fixtures Pending", JOptionPane.WARNING_MESSAGE);
            return;
        }
        manager.advanceRoundFrom(readyRound);
        refreshKnockoutMatches();
    }

    private void checkChampionStatus() {
        RegisteredPlayer champ = manager.getWinner();
        if (champ != null) {
            lblWinnerChamp.setText("🏆 TOURNAMENT CHAMPION: " + champ.getName().toUpperCase() + " 🏆");
            lblWinnerChamp.setOpaque(true);
        } else {
            lblWinnerChamp.setText("");
            lblWinnerChamp.setOpaque(false);
        }
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(NEON_GREEN);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleSecondaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(Color.decode("#222222"));
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(Color.decode("#444444"), 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}