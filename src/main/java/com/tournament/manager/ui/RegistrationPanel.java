package com.tournament.manager.ui;

import com.tournament.manager.core.TournamentManager;
import com.tournament.manager.models.RegisteredPlayer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class RegistrationPanel extends JPanel {

    private final TournamentManager manager;
    
    // Form Inputs
    private final JTextField txtName;
    private final JTextField txtContact;
    private final JTextField txtEmail;
    private final JTextField txtReceipt;
    
    // Table & Summary Components
    private final JTable playerTable;
    private final DefaultTableModel tableModel;
    private final JLabel lblTotalPlayers;

    // EA FC 26 Theme Palette
    private final Color BG_DARK = Color.decode("#050505");
    private final Color BG_CARD = Color.decode("#111111");
    private final Color NEON_GREEN = Color.decode("#00FF33");
    private final Color TEXT_WHITE = Color.decode("#FFFFFF");
    private final Color TEXT_GRAY = Color.decode("#AAAAAA");

    public RegistrationPanel(TournamentManager manager) {
        this.manager = manager;

        setLayout(new BorderLayout(20, 20));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // LEFT SIDE: REGISTRATION FORM CARD
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(BG_CARD);
        formCard.setPreferredSize(new Dimension(420, 0));
        formCard.setBorder(BorderFactory.createLineBorder(Color.decode("#222222"), 1));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 20, 12, 20);
        gbc.gridx = 0;

        // Header Title
        JLabel lblHeader = new JLabel("PLAYER REGISTRATION", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(NEON_GREEN);
        gbc.gridy = 0; gbc.gridwidth = 2;
        formCard.add(lblHeader, gbc);
        gbc.gridwidth = 1; // Reset gridwidth

        // Name Form Field
        gbc.gridy = 1; formCard.add(createFormLabel("Name"), gbc);
        txtName = createFormField();
        gbc.gridy = 2; formCard.add(txtName, gbc);

        // Contact Field
        gbc.gridy = 3; formCard.add(createFormLabel("Contact No."), gbc);
        txtContact = createFormField();
        gbc.gridy = 4; formCard.add(txtContact, gbc);

        // Email Field
        gbc.gridy = 5; formCard.add(createFormLabel("Email"), gbc);
        txtEmail = createFormField();
        gbc.gridy = 6; formCard.add(txtEmail, gbc);

        // Receipt Row Components
        gbc.gridy = 7; formCard.add(createFormLabel("Payment Receipt"), gbc);
        
        JPanel receiptRow = new JPanel(new BorderLayout(10, 0));
        receiptRow.setBackground(BG_CARD);
        txtReceipt = createFormField();
        txtReceipt.setEditable(false);
        txtReceipt.setText("receipt_screenshot.png");
        
        JButton btnBrowse = new JButton("Browse");
        styleSecondaryButton(btnBrowse);
        btnBrowse.setPreferredSize(new Dimension(90, 35));
        
        receiptRow.add(txtReceipt, BorderLayout.CENTER);
        receiptRow.add(btnBrowse, BorderLayout.EAST);
        gbc.gridy = 8; formCard.add(receiptRow, gbc);

        // Success Indicator Badge
        JLabel lblStatus = new JLabel("✓ Receipt Uploaded Successfully!", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(NEON_GREEN);
        gbc.gridy = 9; formCard.add(lblStatus, gbc);

        // Action Buttons Row (Register / Autofill)
        JPanel btnActionRow = new JPanel(new GridLayout(1, 2, 15, 0));
        btnActionRow.setBackground(BG_CARD);
        
        JButton btnRegister = new JButton("REGISTER");
        stylePrimaryButton(btnRegister);
        btnRegister.addActionListener(e -> handleManualRegistration());

        JButton btnAutofill = new JButton("🎲 AUTOFILL 48");
        styleSecondaryButton(btnAutofill);
        btnAutofill.addActionListener(e -> {
            manager.autofill();
            refresh();
        });

        btnActionRow.add(btnRegister);
        btnActionRow.add(btnAutofill);
        gbc.gridy = 10; gbc.insets = new Insets(25, 20, 20, 20);
        formCard.add(btnActionRow, gbc);

        // FIX: Spacer push to clean up vertical form layout properties
        gbc.gridy = 11;
        gbc.weighty = 1.0;
        formCard.add(Box.createVerticalGlue(), gbc);


        // RIGHT SIDE: SYSTEM ROSTER MATRIX TABLE
        JPanel tableContainer = new JPanel(new BorderLayout(0, 15));
        tableContainer.setBackground(BG_DARK);

        JLabel lblTableTitle = new JLabel("REGISTERED PLAYERS LIST", SwingConstants.LEFT);
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTableTitle.setForeground(TEXT_WHITE);
        tableContainer.add(lblTableTitle, BorderLayout.NORTH);

        // Columns config matching Mockup #3
        String[] columns = {"#", "Name", "Contact No.", "Email", "Receipt"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        playerTable = new JTable(tableModel);
        stylePlayerTable();

        JScrollPane tableScroll = new JScrollPane(playerTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Color.decode("#222222"), 1));
        tableScroll.getViewport().setBackground(BG_CARD);
        tableContainer.add(tableScroll, BorderLayout.CENTER);

        // Bottom Tracker Footer Info Label
        lblTotalPlayers = new JLabel("Total Registered Players: 0 / 48");
        lblTotalPlayers.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalPlayers.setForeground(NEON_GREEN);
        tableContainer.add(lblTotalPlayers, BorderLayout.SOUTH);

        // Add Main Layout Split Blocks
        add(formCard, BorderLayout.WEST);
        add(tableContainer, BorderLayout.CENTER);

        refresh();
    }

    private JLabel createFormLabel(String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_GRAY);
        return label;
    }

    private JTextField createFormField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(BG_DARK);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(NEON_GREEN);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#333333"), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(NEON_GREEN);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleSecondaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(Color.decode("#222222"));
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(Color.decode("#444444"), 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void stylePlayerTable() {
        playerTable.setRowHeight(38);
        playerTable.setBackground(BG_CARD);
        playerTable.setForeground(TEXT_WHITE);
        playerTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        playerTable.setGridColor(Color.decode("#1A1A1A"));
        playerTable.setShowVerticalLines(false);

        // Header Configuration
        JTableHeader header = playerTable.getTableHeader();
        header.setBackground(Color.decode("#181818"));
        header.setForeground(NEON_GREEN);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, NEON_GREEN));

        // FIX: Bulletproof Renderers to avoid dark-theme text dropouts
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(table, val, isSel, hasFocus, r, c);
                comp.setBackground(BG_CARD);
                comp.setForeground(TEXT_WHITE);
                setHorizontalAlignment(JLabel.CENTER);
                return comp;
            }
        };
        
        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(table, val, isSel, hasFocus, r, c);
                comp.setBackground(BG_CARD);
                comp.setForeground(TEXT_WHITE);
                setHorizontalAlignment(JLabel.LEFT);
                return comp;
            }
        };

        playerTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        playerTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        playerTable.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);
        playerTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        playerTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        playerTable.getColumnModel().getColumn(3).setCellRenderer(leftRenderer);
        playerTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        
        // Render View Receipt field link as colored item
        DefaultTableCellRenderer receiptRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                JLabel cLabel = (JLabel) super.getTableCellRendererComponent(table, "View", isSel, hasFocus, r, c);
                cLabel.setBackground(BG_CARD);
                cLabel.setForeground(NEON_GREEN);
                cLabel.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 12));
                cLabel.setHorizontalAlignment(JLabel.CENTER);
                return cLabel;
            }
        };
        playerTable.getColumnModel().getColumn(4).setCellRenderer(receiptRenderer);
    }

    private void handleManualRegistration() {
        String name = txtName.getText().trim();
        String contact = txtContact.getText().trim();
        String email = txtEmail.getText().trim();

        if (name.isEmpty() || contact.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all player credential parameters fields first.");
            return;
        }

        try {
            RegisteredPlayer p = new RegisteredPlayer(name, contact, email, "receipt.png");
            manager.register(p);
            
            // Clean up inputs on system success
            txtName.setText("");
            txtContact.setText("");
            txtEmail.setText("");
            
            refresh();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<RegisteredPlayer> currentList = manager.getRegistrations();

        for (int i = 0; i < currentList.size(); i++) {
            RegisteredPlayer p = currentList.get(i);
            tableModel.addRow(new Object[]{
                    (i + 1),
                    p.getName(),
                    p.getContactNo(),
                    p.getEmail(),
                    "View"
            });
        }

        lblTotalPlayers.setText("Total Registered Players: " + currentList.size() + " / " + TournamentManager.TOTAL_PLAYERS);
    }
}