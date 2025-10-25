package views;

import javax.swing.JOptionPane;
import java.sql.*;
import conexion.Conexion;
import conexion.Sesion;
import models.*;
import java.awt.*;
import javax.swing.*;

public class Login extends javax.swing.JFrame {

    public Login() {
        initComponents();
        Estilo();
    }

    private void Estilo() {
        Font roboto = new Font("Roboto", Font.PLAIN, 14);
        Color fondoSuave = new Color(255, 251, 246);
        Color textoElegante = new Color(102, 51, 0);
        Color doradoClaro = new Color(255, 248, 220);
        Color bordeDorado = new Color(255, 195, 41);
        Color naranjaHover = new Color(255, 160, 0);

        getContentPane().setBackground(fondoSuave);
        jPanel1.setBackground(bordeDorado);
        jPanel1.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        LblBienvenido.setFont(new Font("Roboto", Font.BOLD, 16));
        LblBienvenido.setForeground(Color.WHITE);
        JLabel[] labels = {
            LblSubtitulo, LblEmail, LblContrasena, LblCuenta, LblRegistrate
        };
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);
            if (lbl == LblBienvenido || lbl == LblSubtitulo) {
                lbl.setForeground(Color.WHITE);
            } else if (lbl == LblRegistrate) {
                lbl.setForeground(naranjaHover);
            } else {
                lbl.setForeground(textoElegante);
            }
        }

        JTextField[] campos = {TxtEmail, TxtContrasena};
        for (JTextField txt : campos) {
            txt.setFont(roboto);
            txt.setBackground(Color.WHITE);
            txt.setForeground(textoElegante);
            txt.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bordeDorado),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        }

        BtnInicioSesion.setFont(roboto);
        BtnInicioSesion.setBackground(bordeDorado);
        BtnInicioSesion.setForeground(Color.WHITE);
        BtnInicioSesion.setFocusPainted(false);
        BtnInicioSesion.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        LblRegistrate = new javax.swing.JLabel();
        TxtEmail = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        LblBienvenido = new javax.swing.JLabel();
        LblSubtitulo = new javax.swing.JLabel();
        LblEmail = new javax.swing.JLabel();
        LblContrasena = new javax.swing.JLabel();
        BtnInicioSesion = new javax.swing.JButton();
        LblCuenta = new javax.swing.JLabel();
        TxtContrasena = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        LblRegistrate.setBackground(new java.awt.Color(255, 195, 41));
        LblRegistrate.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        LblRegistrate.setForeground(new java.awt.Color(255, 195, 41));
        LblRegistrate.setText("Resgistrate ya");
        LblRegistrate.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblRegistrateMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                LblRegistrateMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                LblRegistrateMouseExited(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 195, 41));

        LblBienvenido.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblBienvenido.setForeground(new java.awt.Color(255, 255, 255));
        LblBienvenido.setText("Bienvenido");

        LblSubtitulo.setForeground(new java.awt.Color(255, 255, 255));
        LblSubtitulo.setText("Inicia sesion en");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblSubtitulo)
                    .addComponent(LblBienvenido))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(LblBienvenido)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LblSubtitulo)
                .addGap(24, 24, 24))
        );

        LblEmail.setText("E-mail");

        LblContrasena.setText("Contraseña");

        BtnInicioSesion.setBackground(new java.awt.Color(255, 195, 41));
        BtnInicioSesion.setForeground(new java.awt.Color(255, 255, 255));
        BtnInicioSesion.setText("Inicia sesion");
        BtnInicioSesion.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                BtnInicioSesionMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                BtnInicioSesionMouseExited(evt);
            }
        });
        BtnInicioSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnInicioSesionActionPerformed(evt);
            }
        });

        LblCuenta.setText("No tienes cuenta?");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(73, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblCuenta)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(LblRegistrate))
                    .addComponent(BtnInicioSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(72, 72, 72))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(LblContrasena)
                    .addComponent(LblEmail)
                    .addComponent(TxtEmail, javax.swing.GroupLayout.DEFAULT_SIZE, 245, Short.MAX_VALUE)
                    .addComponent(TxtContrasena))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(LblEmail)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(TxtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(LblContrasena)
                .addGap(18, 18, 18)
                .addComponent(TxtContrasena, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21)
                .addComponent(BtnInicioSesion)
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblCuenta)
                    .addComponent(LblRegistrate))
                .addContainerGap(38, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnInicioSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnInicioSesionActionPerformed
        String user = TxtEmail.getText();
        String pass = TxtContrasena.getText();

        String query = """
    SELECT u.id_usuario, u.correo, u.contrasena,
           IFNULL(c.nombre, '') AS nombre,
           t.nombre_tipo AS tipo_usuario,
           u.estado_cuenta
    FROM usuarios u
    JOIN tipousuario t ON u.id_tipo_usuario = t.id_tipo_usuario
    LEFT JOIN clientes c ON u.id_usuario = c.id_usuario
    WHERE u.correo = ?
    """;

        try (Connection con = Conexion.obtenerConexion("root", "admin"); PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int idUsuario = rs.getInt("id_usuario");
                String p = rs.getString("contrasena");
                String tipo = rs.getString("tipo_usuario");
                String estadoCuenta = rs.getString("estado_cuenta");

                if (!estadoCuenta.equalsIgnoreCase("activa")) {
                    JOptionPane.showMessageDialog(null, "Tu cuenta está inactiva. Contacta al administrador.");
                    return;
                }

                if (pass.equals(p)) {
                    Sesion.idUsuario = idUsuario;
                    Sesion.nombreUsuario = rs.getString("nombre");

                    if (tipo.equals("Cliente")) {

                        String clienteQuery = "SELECT id_cliente FROM clientes WHERE id_usuario = ?";
                        try (PreparedStatement psCliente = con.prepareStatement(clienteQuery)) {
                            psCliente.setInt(1, idUsuario);
                            ResultSet rsCliente = psCliente.executeQuery();
                            if (rsCliente.next()) {
                                Sesion.idCliente = rsCliente.getInt("id_cliente");
                            } else {
                                JOptionPane.showMessageDialog(null, "No se encontró el cliente asociado al usuario.");
                                return;
                            }
                        }
                    }
                    switch (tipo) {
                        case "Cliente":
                            Sesion.dbUser = "Cliente";
                            Sesion.dbPass = "123";
                            break;
                        case "Recepcionista":
                            Sesion.dbUser = "admin_basico";
                            Sesion.dbPass = "123";
                            break;
                        case "Admin":
                            Sesion.dbUser = "admin_total";
                            Sesion.dbPass = "123";
                            break;
                    }

                    Connection rol = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass);

                    if (rol != null) {
                        switch (tipo) {
                            case "Cliente":
                                Cliente ventanaCliente = new Cliente();
                                ventanaCliente.setVisible(true);
                                ventanaCliente.setLocationRelativeTo(null);
                                ventanaCliente.setTitle("Reserva");
                                this.dispose();
                                break;
                            case "Recepcionista":
                                Recepcionista ventanaRecepcionista = new Recepcionista();
                                ventanaRecepcionista.setVisible(true);
                                ventanaRecepcionista.setLocationRelativeTo(null);
                                ventanaRecepcionista.setTitle("Recepcionista");
                                this.dispose();
                                break;
                            case "Admin":
                                Admin ventanaAdmin = new Admin();
                                ventanaAdmin.setVisible(true);
                                ventanaAdmin.setLocationRelativeTo(null);
                                ventanaAdmin.setTitle("Gestor de base de datos");
                                this.dispose();
                                break;
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Error con permisos del rol.");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Contraseña incorrecta.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Usuario no existe.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error de conexión: " + ex.getMessage());
        }

    }//GEN-LAST:event_BtnInicioSesionActionPerformed

    private void LblRegistrateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblRegistrateMouseClicked
        Registro ventanaRegistro = new Registro();
        ventanaRegistro.setVisible(true);
        ventanaRegistro.setLocationRelativeTo(null);
        this.dispose();
        ventanaRegistro.setTitle("Registro de cuenta");

// TODO add your handling code here:
    }//GEN-LAST:event_LblRegistrateMouseClicked

    private void BtnInicioSesionMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnInicioSesionMouseEntered
        BtnInicioSesion.setBackground(new Color(255, 160, 0));        // TODO add your handling code here:
    }//GEN-LAST:event_BtnInicioSesionMouseEntered

    private void BtnInicioSesionMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnInicioSesionMouseExited
        BtnInicioSesion.setBackground(new Color(255, 195, 41));        // TODO add your handling code here:
    }//GEN-LAST:event_BtnInicioSesionMouseExited

    private void LblRegistrateMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblRegistrateMouseEntered
        LblRegistrate.setForeground(new Color(255, 215, 0));        // TODO add your handling code here:
    }//GEN-LAST:event_LblRegistrateMouseEntered

    private void LblRegistrateMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblRegistrateMouseExited
        LblRegistrate.setForeground(new Color(255, 140, 0));        // TODO add your handling code here:
    }//GEN-LAST:event_LblRegistrateMouseExited

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnInicioSesion;
    private javax.swing.JLabel LblBienvenido;
    private javax.swing.JLabel LblContrasena;
    private javax.swing.JLabel LblCuenta;
    private javax.swing.JLabel LblEmail;
    private javax.swing.JLabel LblRegistrate;
    private javax.swing.JLabel LblSubtitulo;
    private javax.swing.JTextField TxtContrasena;
    private javax.swing.JTextField TxtEmail;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
