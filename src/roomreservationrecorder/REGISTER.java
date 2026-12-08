/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package roomreservationrecorder;

/**
 *
 * @author Aiza Mae
 */
public class REGISTER extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(REGISTER.class.getName());

   

    
public REGISTER() {

    initComponents();

    setTitle("Register Admin Account");
    setDefaultCloseOperation(
        javax.swing.WindowConstants.DISPOSE_ON_CLOSE
    );
    setResizable(false);

    // SET CORRECT WINDOW SIZE
    jPanel1.setPreferredSize(
        new java.awt.Dimension(480, 360)
    );

    jPanel1.setMinimumSize(
        new java.awt.Dimension(480, 360)
    );

    // PUT BACKGROUND IMAGE BEHIND EVERYTHING
    jPanel1.setComponentZOrder(
        jLabel4,
        jPanel1.getComponentCount() - 1
    );

    // BRING INPUT FIELDS TO FRONT
    jPanel1.setComponentZOrder(jTextField1, 0);
    jPanel1.setComponentZOrder(jTextField2, 0);
    jPanel1.setComponentZOrder(jTextField3, 0);

    // BRING LABELS TO FRONT
    jPanel1.setComponentZOrder(jLabel1, 0);
    jPanel1.setComponentZOrder(jLabel2, 0);
    jPanel1.setComponentZOrder(jLabel3, 0);

    // BRING BUTTON TO FRONT
    jPanel1.setComponentZOrder(jButton1, 0);

    // CONNECT CREATE ACCOUNT BUTTON
    jButton1.addActionListener(e -> createAccount());

    // RESTORE WINDOW SIZE
    pack();

    // CENTER WINDOW
    setLocationRelativeTo(null);
    }

    // CREATE AND SAVE ADMIN ACCOUNT
    private void createAccount() {

    String username = jTextField2.getText().trim();
    String password = jTextField3.getText();
    String confirmPassword = jTextField1.getText();

    // CHECK EMPTY FIELDS
    if (username.isEmpty() ||
        password.isEmpty() ||
        confirmPassword.isEmpty()) {

        javax.swing.JOptionPane.showMessageDialog(
            this, "Please complete all fields."
        );
        return;
    }

    // CHECK PASSWORD
    if (password.length() < 6) {
        javax.swing.JOptionPane.showMessageDialog(
            this, "Password must contain at least 6 characters."
        );
        return;
    }

    // CONFIRM PASSWORD
    if (!password.equals(confirmPassword)) {
        javax.swing.JOptionPane.showMessageDialog(
            this, "Passwords do not match!"
        );
        return;
    }

    char[] passwordChars = password.toCharArray();

    try {

        // THIS IS WHERE YOU CALL ACCOUNTFILEHANDLER
        boolean saved = AccountFileHandler.registerAccount(
            username, passwordChars
        );

        if (saved) {

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Admin account created successfully!"
            );

            jTextField1.setText("");
            jTextField2.setText("");
            jTextField3.setText("");

            this.dispose();

        } else {

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Username already exists!"
            );
        }

    } catch (java.io.IOException |
             java.security.GeneralSecurityException ex) {

        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Error saving account: " + ex.getMessage()
        );

    } finally {

        java.util.Arrays.fill(passwordChars, '\0');
    }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(null);

        jTextField1.setBackground(new java.awt.Color(255, 255, 255));
        jTextField1.setForeground(new java.awt.Color(153, 153, 153));
        jTextField1.addActionListener(this::jTextField1ActionPerformed);
        jPanel1.add(jTextField1);
        jTextField1.setBounds(140, 210, 170, 32);

        jTextField2.setBackground(new java.awt.Color(255, 255, 255));
        jTextField2.setForeground(new java.awt.Color(153, 153, 153));
        jTextField2.addActionListener(this::jTextField2ActionPerformed);
        jPanel1.add(jTextField2);
        jTextField2.setBounds(140, 90, 170, 32);

        jTextField3.setBackground(new java.awt.Color(255, 255, 255));
        jTextField3.setForeground(new java.awt.Color(153, 153, 153));
        jTextField3.addActionListener(this::jTextField3ActionPerformed);
        jPanel1.add(jTextField3);
        jTextField3.setBounds(140, 150, 170, 32);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Confirm Password:");
        jPanel1.add(jLabel1);
        jLabel1.setBounds(140, 190, 90, 20);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Admin User:");
        jPanel1.add(jLabel2);
        jLabel2.setBounds(140, 70, 74, 20);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Create Password:");
        jPanel1.add(jLabel3);
        jLabel3.setBounds(140, 130, 90, 20);

        jButton1.setBackground(new java.awt.Color(255, 102, 255));
        jButton1.setForeground(new java.awt.Color(51, 51, 51));
        jButton1.setText("CREATE ADMIN ACCOUNT");
        jButton1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel1.add(jButton1);
        jButton1.setBounds(140, 250, 170, 30);

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/roomreservationrecorder/Home background.jpg"))); // NOI18N
        jPanel1.add(jLabel4);
        jLabel4.setBounds(-3, -4, 480, 360);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new REGISTER().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    // End of variables declaration//GEN-END:variables
}
