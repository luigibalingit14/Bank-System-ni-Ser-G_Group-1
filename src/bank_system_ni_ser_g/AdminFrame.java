package bank_system_ni_ser_g;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;

public class AdminFrame extends javax.swing.JFrame {

    DefaultTableModel tableModel;

 public AdminFrame() {
        initComponents();
         setupTable(); // Itago muna natin
         

        
        // --- FORCE GLASSMORPHISM SA TABLE ---
        glassScrollPane1.setOpaque(false);
        glassScrollPane1.getViewport().setOpaque(false);
        glassScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder()); 
        
        // Itago muna natin itong table codes para maka-build
        jTableCustomers.setOpaque(false);
        ((javax.swing.table.DefaultTableCellRenderer)jTableCustomers.getDefaultRenderer(Object.class)).setOpaque(false);
         jTableCustomers.setShowGrid(false); 
        jTableCustomers.setForeground(java.awt.Color.WHITE); 
      
        
        loadDataFromDatabase(null); // Itago muna natin 
    }


    private void setupTable() {
        String[] columns = {"Account Number", "Name", "Balance", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Para hindi ma-edit nang direkta yung table cells
            }
        };
        jTableCustomers.setModel(tableModel);
    }

    // Ito ang method na kukuha ng totoong data sa database mo
private void loadDataFromDatabase(String searchQuery) {
        tableModel.setRowCount(0); 
        try {
            Connection conn = DBConnection.connect();
            
            // DITO TAYO NAGBAGO: Hindi na isasama si 'Admin' sa pag-select
            String sql = "SELECT account_number, name, balance, status FROM accounts WHERE name != 'Admin'";
            PreparedStatement pst;

            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                // Kung may hinahanap, idadagdag natin ang AND condition
                sql += " AND (name LIKE ? OR account_number = ?)";
                pst = conn.prepareStatement(sql);
                pst.setString(1, "%" + searchQuery + "%");
                pst.setString(2, searchQuery);
            } else {
                pst = conn.prepareStatement(sql); 
            }

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String accNum = rs.getString("account_number");
                String name = rs.getString("name");
                double bal = rs.getDouble("balance");
                String status = rs.getString("status");

                String formattedBalance = String.format("%,.2f", bal);
                tableModel.addRow(new Object[]{accNum, name, formattedBalance, status});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


// ==========================================
    // ACTION METHODS PARA SA BUTTONS
    // ==========================================

    private void searchCustomerAction() {
        String keyword = txtSearch.getText().trim();
        loadDataFromDatabase(keyword.isEmpty() ? null : keyword);
    }

    private void addCustomerAction() {
    try {
        String name = JOptionPane.showInputDialog(this, "Enter Customer Name:");
        if (name == null || name.trim().isEmpty()) return;

        String pin = JOptionPane.showInputDialog(this, "Assign a 4-digit PIN:");
        if (pin == null || !pin.matches("\\d{4}")) {
            JOptionPane.showMessageDialog(this, "Invalid PIN. Must be exactly 4 digits.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ✅ CASE STUDY: Min ₱100 for initial deposit
        String initialDepositStr = JOptionPane.showInputDialog(this, "Initial Deposit Amount (Min ₱100):");
        if (initialDepositStr == null) return;
        double initialDeposit = Double.parseDouble(initialDepositStr);
        
        if (initialDeposit < 100) {
            JOptionPane.showMessageDialog(this, "Initial deposit must be at least ₱100.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ✅ GENERATE FORMATTED ACCOUNT NUMBER (matches case study: 0123-4567-8901)
        String accNumStr = generateFormattedAccountNumber();
        
        // ✅ CHECK IF ACCOUNT NUMBER ALREADY EXISTS
        if (isAccountExists(accNumStr)) {
            accNumStr = generateFormattedAccountNumber(); // Retry once
        }

        String sql = "INSERT INTO accounts (account_number, name, balance, pin, status, failed_attempts) VALUES (?, ?, ?, ?, 'Active', 0)";
        
        try (Connection conn = DBConnection.connect();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setString(1, accNumStr);
            pst.setString(2, name.trim());
            pst.setDouble(3, initialDeposit);
            pst.setString(4, pin);
            pst.executeUpdate();
        }

        JOptionPane.showMessageDialog(this, 
            "✅ Customer Added Successfully!\nAccount Number: " + accNumStr, 
            "Success", JOptionPane.INFORMATION_MESSAGE);
        loadDataFromDatabase(null); // Refresh table
            
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Invalid amount entered.", "Error", JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

// ✅ HELPER: Generate formatted account number (XXXX-XXXX-XXXX)
    private String generateFormattedAccountNumber() {
    long randomAcc = (long) (Math.random() * 9000000000L) + 1000000000L;
    String acc = String.valueOf(randomAcc);
    // Format: 0123-4567-8901
    return acc.substring(0,4) + "-" + acc.substring(4,8) + "-" + acc.substring(8);
}

// ✅ HELPER: Check if account number exists
    private boolean isAccountExists(String accNum) {
    String sql = "SELECT COUNT(*) FROM accounts WHERE account_number = ?";
    try (Connection conn = DBConnection.connect();
         PreparedStatement pst = conn.prepareStatement(sql)) {
        pst.setString(1, accNum);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
    }

    private void editNameAction() {
        int row = jTableCustomers.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accNum = jTableCustomers.getValueAt(row, 0).toString();
        String oldName = jTableCustomers.getValueAt(row, 1).toString();

        String newName = JOptionPane.showInputDialog(this, "Enter new name for Account " + accNum + ":", oldName);
        if (newName != null && !newName.trim().isEmpty() && !newName.equals(oldName)) {
            try {
                Connection conn = DBConnection.connect();
                String sql = "UPDATE accounts SET name = ? WHERE account_number = ?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, newName);
                pst.setString(2, accNum);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Name updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadDataFromDatabase(null);
                conn.close();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error updating name: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void changePinAction() {
        int row = jTableCustomers.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accNum = jTableCustomers.getValueAt(row, 0).toString();
        String newPin = JOptionPane.showInputDialog(this, "Enter new 4-digit PIN for Account " + accNum + ":");
        
        if (newPin != null && newPin.trim().length() == 4 && newPin.matches("\\d+")) {
            try {
                Connection conn = DBConnection.connect();
                String sql = "UPDATE accounts SET pin = ? WHERE account_number = ?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, newPin);
                pst.setString(2, accNum);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "PIN successfully updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
                conn.close();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error updating PIN: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (newPin != null) {
            JOptionPane.showMessageDialog(this, "Invalid PIN. Must be exactly 4 numbers.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void transferFundAction() {
   int row = jTableCustomers.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Select the SENDER'S account from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String senderAccNum = jTableCustomers.getValueAt(row, 0).toString();
    
    try {
        String receiverAccNum = JOptionPane.showInputDialog(this, "Enter RECIPIENT Account Number:");
        if (receiverAccNum == null || receiverAccNum.trim().isEmpty()) return;
        if (senderAccNum.equals(receiverAccNum)) {
            JOptionPane.showMessageDialog(this, "Cannot transfer to the same account.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ✅ VALIDATE RECEIVER EXISTS
        if (!isAccountExists(receiverAccNum)) {
            JOptionPane.showMessageDialog(this, "Recipient account not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String amountStr = JOptionPane.showInputDialog(this, "Enter Amount to Transfer:");
        if (amountStr == null) return;
        double amount = Double.parseDouble(amountStr);

        // ✅ CASE STUDY: Min ₱1,000 for transfer
        if (amount < 1000) {
            JOptionPane.showMessageDialog(this, "Fund Transfer amount must be ₱1,000 or higher.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ✅ CASE STUDY: ₱25 fee per ₱1,000 transferred
        int fee = (int) (amount / 1000) * 25;
        double totalDeduction = amount + fee;

        try (Connection conn = DBConnection.connect()) {
            conn.setAutoCommit(false);
            
            // Check sender balance
            String balSql = "SELECT balance FROM accounts WHERE account_number = ?";
            try (PreparedStatement balPst = conn.prepareStatement(balSql)) {
                balPst.setString(1, senderAccNum);
                ResultSet rs = balPst.executeQuery();
                if (rs.next() && rs.getDouble("balance") < totalDeduction) {
                    JOptionPane.showMessageDialog(this, 
                        "Insufficient fund! Need ₱" + String.format("%,.2f", totalDeduction) + 
                        " (₱" + String.format("%,.2f", amount) + " + ₱" + fee + " fee)", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    conn.rollback();
                    return;
                }
            }

            // Deduct from Sender (amount + fee)
            String deductSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
            try (PreparedStatement deductPst = conn.prepareStatement(deductSql)) {
                deductPst.setDouble(1, totalDeduction);
                deductPst.setString(2, senderAccNum);
                deductPst.executeUpdate();
            }

            // Add to Receiver (amount ONLY - fee stays with bank)
            String addSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
            try (PreparedStatement addPst = conn.prepareStatement(addSql)) {
                addPst.setDouble(1, amount);
                addPst.setString(2, receiverAccNum);
                int rows = addPst.executeUpdate();
                
                if (rows == 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Recipient account not found! Transfer Cancelled.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, 
                "✅ Transfer Successful!\nAmount: ₱" + String.format("%,.2f", amount) + 
                "\nTransfer Fee: ₱" + fee, 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            loadDataFromDatabase(null);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Transfer failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            throw ex;
        } finally {
            try (Connection conn = DBConnection.connect()) {
                conn.setAutoCommit(true);
            }
        }
            
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Please enter a valid number for amount.", "Error", JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    }

    private void toggleStatusAction() {
        int row = jTableCustomers.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Please select a customer from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String accNum = jTableCustomers.getValueAt(row, 0).toString();
    String currentStatus = jTableCustomers.getValueAt(row, 3).toString(); 
    String newStatus = currentStatus.equalsIgnoreCase("Active") ? "Blocked" : "Active";

    int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to " + newStatus.toLowerCase() + " account " + accNum + "?", 
            "Confirm Status Change", JOptionPane.YES_NO_OPTION);

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            // ✅ RESET failed_attempts TO 0 WHEN ACTIVATING
            String sql = "UPDATE accounts SET status = ?, failed_attempts = CASE WHEN ? = 'Active' THEN 0 ELSE failed_attempts END WHERE account_number = ?";
            
            try (Connection conn = DBConnection.connect();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                
                pst.setString(1, newStatus);
                pst.setString(2, newStatus);
                pst.setString(3, accNum);
                pst.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, 
                "✅ Account status changed to " + newStatus, "Success", JOptionPane.INFORMATION_MESSAGE);
            loadDataFromDatabase(null); 
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    }

    private void logoutAction() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose(); 
            // new LoginFrame().setVisible(true); // Alisin ang comment dito kung may Login frame na
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        txtSearch = new customcontrols.ModernTextbox();
        btnSearch = new customcontrols.GlassButton();
        btnShowAll = new customcontrols.GlassButton();
        btnAddCustumer = new customcontrols.GlassButton();
        btnEditName = new customcontrols.GlassButton();
        btnChangePIN = new customcontrols.GlassButton();
        btnTransferFund = new customcontrols.GlassButton();
        btnActivateBlockAccount = new customcontrols.GlassButton();
        btnLogout = new customcontrols.GlassButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        glassScrollPane1 = new customcontrols.GlassScrollPane();
        jTableCustomers = new customcontrols.GlassTable();
        modernLabel1 = new customcontrols.ModernLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Search:");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 190, 90, 40));

        txtSearch.setForeground(new java.awt.Color(255, 255, 255));
        getContentPane().add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 190, 390, 40));

        btnSearch.setText("Search");
        btnSearch.addActionListener(this::btnSearchActionPerformed);
        getContentPane().add(btnSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 190, 180, 40));

        btnShowAll.setText("Show All");
        btnShowAll.addActionListener(this::btnShowAllActionPerformed);
        getContentPane().add(btnShowAll, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 190, 180, 40));

        btnAddCustumer.setText("Add Customer ");
        btnAddCustumer.addActionListener(this::btnAddCustumerActionPerformed);
        getContentPane().add(btnAddCustumer, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 640, 180, 60));

        btnEditName.setText("Edit Name");
        btnEditName.addActionListener(this::btnEditNameActionPerformed);
        getContentPane().add(btnEditName, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 640, 180, 60));

        btnChangePIN.setText("Change PIN");
        btnChangePIN.addActionListener(this::btnChangePINActionPerformed);
        getContentPane().add(btnChangePIN, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 640, 180, 60));

        btnTransferFund.setText("Transfer Fund");
        btnTransferFund.addActionListener(this::btnTransferFundActionPerformed);
        getContentPane().add(btnTransferFund, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 640, 180, 60));

        btnActivateBlockAccount.setText("Activate / Block Account");
        btnActivateBlockAccount.addActionListener(this::btnActivateBlockAccountActionPerformed);
        getContentPane().add(btnActivateBlockAccount, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 710, 180, 60));

        btnLogout.setText("Logout");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);
        getContentPane().add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 710, 180, 60));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText(" Richard Gwapo Banking Corporation");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, 490, 57));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("RGBC");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, 390, -1));

        jTableCustomers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        glassScrollPane1.setViewportView(jTableCustomers);

        getContentPane().add(glassScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 240, 870, 380));

        modernLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Admin bg.jpg"))); // NOI18N
        getContentPane().add(modernLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1030, 850));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTransferFundActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTransferFundActionPerformed
     
        transferFundAction();
    }//GEN-LAST:event_btnTransferFundActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed

        loadDataFromDatabase(null); 
        txtSearch.setText(""); // I-clear yung textbox
    }//GEN-LAST:event_btnShowAllActionPerformed

    private void btnAddCustumerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddCustumerActionPerformed
       
        addCustomerAction();
        
    }//GEN-LAST:event_btnAddCustumerActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        searchCustomerAction();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnEditNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditNameActionPerformed
        editNameAction();
    }//GEN-LAST:event_btnEditNameActionPerformed

    private void btnChangePINActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePINActionPerformed
        changePinAction();
    }//GEN-LAST:event_btnChangePINActionPerformed

    private void btnActivateBlockAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActivateBlockAccountActionPerformed
        toggleStatusAction();
    }//GEN-LAST:event_btnActivateBlockAccountActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        logoutAction();
    }//GEN-LAST:event_btnLogoutActionPerformed

    /**
     * @param args the command line arguments
     */


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private customcontrols.GlassButton btnActivateBlockAccount;
    private customcontrols.GlassButton btnAddCustumer;
    private customcontrols.GlassButton btnChangePIN;
    private customcontrols.GlassButton btnEditName;
    private customcontrols.GlassButton btnLogout;
    private customcontrols.GlassButton btnSearch;
    private customcontrols.GlassButton btnShowAll;
    private customcontrols.GlassButton btnTransferFund;
    private javax.swing.JScrollPane glassScrollPane1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private customcontrols.GlassTable jTableCustomers;
    private customcontrols.ModernLabel modernLabel1;
    private customcontrols.ModernTextbox txtSearch;
    // End of variables declaration//GEN-END:variables
}
