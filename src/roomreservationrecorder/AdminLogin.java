/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package roomreservationrecorder;

/**
 *
 * @author Aiza Mae
 */
public class AdminLogin extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminLogin.class.getName());

    // CHECK IF ADMIN IS LOGGED IN
    public static boolean isAuthenticated = false;
    
    
public AdminLogin() {

    initComponents();

    setTitle("Admin Login");
    setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
    setResizable(false);

    // FIX PANEL SIZE
    jPanel1.setPreferredSize(
        new java.awt.Dimension(429, 360)
    );

    jPanel1.setMinimumSize(
        new java.awt.Dimension(429, 360)
    );

    // KEEP BACKGROUND IMAGE BEHIND COMPONENTS
    jPanel1.setComponentZOrder(
        jLabel3,
        jPanel1.getComponentCount() - 1
    );

    // BRING COMPONENTS TO FRONT
    jPanel1.setComponentZOrder(jTextField1, 0);
    jPanel1.setComponentZOrder(jPasswordField1, 0);
    jPanel1.setComponentZOrder(jLabel1, 0);
    jPanel1.setComponentZOrder(jLabel2, 0);
    jPanel1.setComponentZOrder(jLabel4, 0);
    jPanel1.setComponentZOrder(jButton3, 0);
    jPanel1.setComponentZOrder(jButton1, 0);

    // RESTORE WINDOW SIZE
    pack();

    // CENTER WINDOW
    setLocationRelativeTo(null);

    // ENTER KEY LOGS IN
    getRootPane().setDefaultButton(jButton3);
    }

    

    
    // ADMIN LOGIN METHOD
    private void loginAdmin() {

    String username = jTextField1.getText().trim();
    char[] password = jPasswordField1.getText().toCharArray();

    // CHECK EMPTY FIELDS
    if (username.isEmpty() || password.length == 0) {

        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Please enter your username and password!"
        );

        java.util.Arrays.fill(password, '\0');
        return;
    }

    try {

        // CHECK ACCOUNT FROM TEXT FILE
        boolean valid = AccountFileHandler.authenticate(
            username, password
        );

        if (valid) {

            // LOGIN SUCCESSFUL
            isAuthenticated = true;

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Welcome, " + username + "!",
                "Login Successful",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
            );

            // OPEN HOME WINDOW
            HOME home = new HOME();
            home.setVisible(true);

            // CLOSE LOGIN WINDOW
            this.dispose();

        } else {

            // LOGIN FAILED
            isAuthenticated = false;

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Invalid username or password!",
                "Login Failed",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );

            jPasswordField1.setText("");
            jPasswordField1.requestFocus();
        }

    } catch (java.io.IOException |
             java.security.GeneralSecurityException ex) {

        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Login error: " + ex.getMessage()
        );

    } finally {

        // CLEAR PASSWORD FROM MEMORY
        java.util.Arrays.fill(password, '\0');
    }
    }

    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jTextField1 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jPasswordField1 = new javax.swing.JPasswordField();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 0, 255));
        jPanel1.setLayout(null);

        jTextField1.setBackground(new java.awt.Color(255, 255, 255));
        jTextField1.setForeground(new java.awt.Color(153, 153, 153));
        jTextField1.addActionListener(this::jTextField1ActionPerformed);
        jPanel1.add(jTextField1);
        jTextField1.setBounds(120, 100, 170, 32);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Admin User:");
        jPanel1.add(jLabel1);
        jLabel1.setBounds(120, 80, 74, 20);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("If you didn't have Admin Account");
        jPanel1.add(jLabel2);
        jLabel2.setBounds(130, 260, 160, 14);

        jButton1.setBackground(new java.awt.Color(255, 102, 255));
        jButton1.setForeground(new java.awt.Color(51, 51, 51));
        jButton1.setText("CREATE ADMIN ACCOUNT");
        jButton1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton1.addActionListener(this::jButton1ActionPerformed);
        jPanel1.add(jButton1);
        jButton1.setBounds(120, 280, 170, 23);

        jButton3.setBackground(new java.awt.Color(204, 204, 204));
        jButton3.setForeground(new java.awt.Color(51, 51, 51));
        jButton3.setText("LOG IN");
        jButton3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton3.addActionListener(this::jButton3ActionPerformed);
        jPanel1.add(jButton3);
        jButton3.setBounds(120, 200, 170, 23);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Password:");
        jPanel1.add(jLabel4);
        jLabel4.setBounds(120, 140, 74, 14);

        jPasswordField1.setBackground(new java.awt.Color(255, 255, 255));
        jPasswordField1.setForeground(new java.awt.Color(153, 153, 153));
        jPasswordField1.addActionListener(this::jPasswordField1ActionPerformed);
        jPanel1.add(jPasswordField1);
        jPasswordField1.setBounds(120, 160, 170, 30);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/roomreservationrecorder/Home background.jpg"))); // NOI18N
        jPanel1.add(jLabel3);
        jLabel3.setBounds(0, 0, 429, 360);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 426, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
          jPasswordField1.requestFocus();
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
     REGISTER register = new REGISTER();

    register.setLocationRelativeTo(this);
    register.setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
          loginAdmin();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jPasswordField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordField1ActionPerformed
        loginAdmin();
    }//GEN-LAST:event_jPasswordField1ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new AdminLogin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
