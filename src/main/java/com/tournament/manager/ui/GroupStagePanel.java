package com.tournament.manager.ui;

import com.tournament.manager.core.TournamentManager;
import com.tournament.manager.models.Group;
import com.tournament.manager.models.GroupStanding;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class GroupStagePanel extends JPanel {

    private final TournamentManager manager;
    private final JPanel groupsContainer;

    // EA FC 26 Theme Palette
    private final Color BG_DARK = Color.decode("#050505");
    private final Color BG_CARD = Color.decode("#111111");
    private final Color NEON_GREEN = Color.decode("#00FF33");
    private final Color TEXT_WHITE = Color.decode("#FFFFFF");

    public GroupStagePanel(TournamentManager manager) {
        this.manager = manager;

        setLayout(new BorderLayout(20, 20));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // TOP CONTROL BAR
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlBar.setBackground(BG_CARD);
        controlBar.setBorder(BorderFactory.createLineBorder(Color.decode("#222222"), 1));

        JButton btnDrawGroups = new JButton("DRAW GROUPS");
        styleSecondaryButton(btnDrawGroups);
        btnDrawGroups.addActionListener(e -> drawGroups());

        JButton btnSimulate = new JButton("SIMULATE MATCHES");
        stylePrimaryButton(btnSimulate);
        btnSimulate.addActionListener(e -> simulateMatches());

        JButton btnAdvance = new JButton("ADVANCE TO KNOCKOUTS");
        styleSecondaryButton(btnAdvance);
        btnAdvance.addActionListener(e -> advanceToKnockouts());

        controlBar.add(btnDrawGroups);
        controlBar.add(btnSimulate);
        controlBar.add(btnAdvance);

        // MAIN GROUPS GRID
        groupsContainer = new JPanel(new GridLayout(3, 4, 15, 15)); // 12 Groups (3 rows, 4 cols)
        groupsContainer.setBackground(BG_DARK);

        JScrollPane scrollPane = new JScrollPane(groupsContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(BG_DARK);

        // Header Title
        JLabel lblHeader = new JLabel("GROUP STAGE STANDINGS", SwingConstants.LEFT);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setForeground(TEXT_WHITE);

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(BG_DARK);
        topPanel.add(lblHeader, BorderLayout.NORTH);
        topPanel.add(controlBar, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        refreshGroups();
    }

    private void drawGroups() {
        if (manager.getRegistrations().size() < TournamentManager.TOTAL_PLAYERS) {
            JOptionPane.showMessageDialog(this, "You need exactly 48 registered players to draw groups.", "Roster Incomplete", JOptionPane.WARNING_MESSAGE);
            return;
        }
        manager.initializeGroupStage();
        refreshGroups();
    }

    private void simulateMatches() {
        if (manager.getGroups().isEmpty() || manager.getGroups().get(0).getPlayers().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please draw the groups first.", "No Groups", JOptionPane.WARNING_MESSAGE);
            return;
        }
        manager.autofillAllGroups();
        refreshGroups();
    }

    private void advanceToKnockouts() {
        boolean success = manager.finalizeGroupsAndPrepareKnockouts();
        if (success) {
            JOptionPane.showMessageDialog(this, "Round of 32 has been generated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            // We will hook this up to swap to the Knockout Panel later
        } else {
            JOptionPane.showMessageDialog(this, "Please simulate all group matches before advancing.", "Matches Pending", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshGroups() {
        groupsContainer.removeAll();
        List<Group> groups = manager.getGroups();

        if (groups == null || groups.isEmpty()) {
            groupsContainer.revalidate();
            groupsContainer.repaint();
            return;
        }

        for (Group group : groups) {
            groupsContainer.add(createGroupTableCard(group));
        }

        groupsContainer.revalidate();
        groupsContainer.repaint();
    }

    private JPanel createGroupTableCard(Group group) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_CARD);
        
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.decode("#333333"), 1), 
                group.getName()
        );
        border.setTitleColor(NEON_GREEN);
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        card.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        String[] columns = {"Player", "P", "GD", "Pts"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        List<GroupStanding> standings = group.getStandings();
        for (GroupStanding s : standings) {
            model.addRow(new Object[]{
                    s.getPlayer().getName(),
                    s.getPlayed(),
                    s.getGoalDifference(),
                    s.getPoints()
            });
        }

        JTable table = new JTable(model);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(Color.decode("#1A1A1A"));
        table.setRowHeight(25);
        table.setShowVerticalLines(false);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JTableHeader header = table.getTableHeader();
        header.setBackground(Color.decode("#181818"));
        header.setForeground(TEXT_WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setBorder(null);

        // Center align the stats columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setBackground(BG_CARD);
        centerRenderer.setForeground(TEXT_WHITE);

        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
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