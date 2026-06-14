package com.tournament.manager.ui;

import com.tournament.manager.core.TournamentManager;
import com.tournament.manager.models.Match;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import java.util.Map;

public class BracketPanel extends JPanel {

    private final TournamentManager manager;
    private final JPanel bracketContainer;
    private final JComboBox<String> roundSelector;

    // EA FC 26 Color Palette
    private final Color BG_DARK = Color.decode("#050505");
    private final Color BG_CARD = Color.decode("#111111");
    private final Color NEON_GREEN = Color.decode("#00FF33");
    private final Color TEXT_WHITE = Color.decode("#FFFFFF");
    private final Color TEXT_GRAY = Color.decode("#AAAAAA");

    public BracketPanel(TournamentManager manager) {
        this.manager = manager;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(BG_DARK);

        // TOP CONTROLS FOR THE KNOCKOUT MATRIX
        JPanel controlDeck = new JPanel(new BorderLayout(15, 0));
        controlDeck.setBackground(BG_DARK);

        // Filter dropdown to view different knockout rounds
        String[] rounds = {"Round of 32", "Round of 16", "Quarter Finals", "Semi Finals", "Final"};
        roundSelector = new JComboBox<>(rounds);
        roundSelector.setFont(new Font("Segoe UI", Font.BOLD, 14));
        roundSelector.setBackground(BG_CARD);
        roundSelector.setForeground(NEON_GREEN);
        roundSelector.setBorder(BorderFactory.createLineBorder(NEON_GREEN, 1));
        roundSelector.addActionListener(e -> refresh());
        controlDeck.add(roundSelector, BorderLayout.WEST);

        JPanel actionButtons = new JPanel(new GridLayout(1, 2, 15, 0));
        actionButtons.setBackground(BG_DARK);

        JButton btnAutofill = new JButton("🎲 AUTOFILL SCORES");
        styleSecondaryButton(btnAutofill);
        btnAutofill.addActionListener(e -> {
            String activeRound = (String) roundSelector.getSelectedItem();
            if (activeRound != null) {
                if (activeRound.equals("Round of 32") && !manager.getKnockoutMatches().containsKey("Round of 32")) {
                    manager.buildRoundOf32();
                }
                manager.autofillRound(activeRound);
                refresh();
            }
        });

        JButton btnAdvance = new JButton("PROCEED TO NEXT ROUND");
        stylePrimaryButton(btnAdvance);
        btnAdvance.addActionListener(e -> {
            String activeRound = (String) roundSelector.getSelectedItem();
            if (activeRound != null) {
                boolean success = manager.advanceRoundFrom(activeRound);
                if (success) {
                    String next = getNextRoundString(activeRound);
                    if (next != null) {
                        roundSelector.setSelectedItem(next);
                    } else {
                        JOptionPane.showMessageDialog(this, "The Grand Champion has been crowned! Check the Results Tab.");
                    }
                    refresh();
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot advance! Make sure all match scores in this round are filled completely without ties.");
                }
            }
        });

        actionButtons.add(btnAutofill);
        actionButtons.add(btnAdvance);
        controlDeck.add(actionButtons, BorderLayout.CENTER);

        add(controlDeck, BorderLayout.NORTH);

        // GRID DISPLAY FOR FIXTURES
        bracketContainer = new JPanel(new GridLayout(0, 2, 20, 15));
        bracketContainer.setBackground(BG_DARK);

        JScrollPane scrollPane = new JScrollPane(bracketContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(NEON_GREEN);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleSecondaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(BG_CARD);
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(TEXT_GRAY, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void refresh() {
        bracketContainer.removeAll();
        String selectedRound = (String) roundSelector.getSelectedItem();
        Map<String, List<Match>> allKnockouts = manager.getKnockoutMatches();

        if (selectedRound.equals("Round of 32") && !allKnockouts.containsKey("Round of 32") && !manager.getRound32Players().isEmpty()) {
            manager.buildRoundOf32();
        }

        List<Match> roundMatches = allKnockouts.get(selectedRound);

        if (roundMatches == null || roundMatches.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(BG_CARD);
            emptyPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
            JLabel label = new JLabel("⚡ ROUND NOT GENERATED. COMPLETE PREVIOUS STAGES!");
            label.setForeground(TEXT_GRAY);
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            emptyPanel.add(label);
            bracketContainer.setLayout(new GridLayout(1, 1));
            bracketContainer.add(emptyPanel);
        } else {
            bracketContainer.setLayout(new GridLayout(0, 2, 20, 15));
            for (int i = 0; i < roundMatches.size(); i++) {
                bracketContainer.add(createKnockoutMatchCard(roundMatches.get(i), i + 1));
            }
        }

        bracketContainer.revalidate();
        bracketContainer.repaint();
    }

    private JPanel createKnockoutMatchCard(Match match, int matchNum) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BG_CARD);
        
        // Neon green border exactly like the Group Stage panels in your mockup
        card.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(NEON_GREEN, 1),
                " MATCH " + matchNum + " ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), NEON_GREEN
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(10, 10, 10, 10);

        JLabel p1Label = new JLabel(match.getPlayer1().getName(), SwingConstants.CENTER);
        p1Label.setForeground(TEXT_WHITE);
        p1Label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c.weightx = 0.4; c.gridx = 0; card.add(p1Label, c);

        JTextField s1 = new JTextField(match.getGoals1() == -1 ? "" : String.valueOf(match.getGoals1()));
        styleScoreBox(s1);
        c.weightx = 0.1; c.gridx = 1; card.add(s1, c);

        JLabel vsLabel = new JLabel("VS", SwingConstants.CENTER);
        vsLabel.setForeground(TEXT_GRAY);
        vsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        c.weightx = 0.05; c.gridx = 2; card.add(vsLabel, c);

        JTextField s2 = new JTextField(match.getGoals2() == -1 ? "" : String.valueOf(match.getGoals2()));
        styleScoreBox(s2);
        c.weightx = 0.1; c.gridx = 3; card.add(s2, c);

        JLabel p2Label = new JLabel(match.getPlayer2().getName(), SwingConstants.CENTER);
        p2Label.setForeground(TEXT_WHITE);
        p2Label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c.weightx = 0.4; c.gridx = 4; card.add(p2Label, c);

        FocusAdapter inputSync = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                try {
                    String v1 = s1.getText().trim();
                    String v2 = s2.getText().trim();
                    if (v1.isEmpty() || v2.isEmpty()) return;

                    int score1 = Integer.parseInt(v1);
                    int score2 = Integer.parseInt(v2);

                    if (score1 >= 0 && score2 >= 0) {
                        match.setScore(score1, score2);
                    }
                } catch (NumberFormatException ex) {
                    // Ignore invalid text
                }
            }
        };
        s1.addFocusListener(inputSync);
        s2.addFocusListener(inputSync);

        return card;
    }

    private void styleScoreBox(JTextField f) {
        f.setHorizontalAlignment(JTextField.CENTER);
        f.setFont(new Font("Consolas", Font.BOLD, 18));
        f.setBackground(BG_DARK);
        f.setForeground(NEON_GREEN);
        f.setCaretColor(NEON_GREEN);
        f.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        f.setPreferredSize(new Dimension(40, 40));
    }

    private String getNextRoundString(String current) {
        switch (current) {
            case "Round of 32": return "Round of 16";
            case "Round of 16": return "Quarter Finals";
            case "Quarter Finals": return "Semi Finals";
            case "Semi Finals": return "Final";
            default: return null;
        }
    }
}