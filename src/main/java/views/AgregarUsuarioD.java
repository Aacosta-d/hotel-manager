/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package views;

import java.sql.*;
import conexion.*;
import javax.swing.JOptionPane;
import models.*;
import java.awt.*;
import javax.swing.*;

/**
 *
 * @author becke
 */
public class AgregarUsuarioD extends javax.swing.JDialog {

    /**
     * Creates new form AgregarUsuarioD
     */
    private Usuario usuario;
    private String modo;

    private void llenarComboEstadoCuenta() {
        CbxEstadoCuenta.removeAllItems();
        CbxEstadoCuenta.addItem("activa");
        CbxEstadoCuenta.addItem("inactiva");
    }

    private void llenarComboTipoUsuario() {
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT nombre_tipo FROM tipousuario";
            try (PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                CbxTipoUsuario.removeAllItems();
                while (rs.next()) {
                    CbxTipoUsuario.addItem(rs.getString("nombre_tipo"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar tipos de usuario: " + e.getMessage());
        }
    }

    private int obtenerIdTipoUsuario(String nombreTipo) {
        int idTipo = -1;
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_tipo_usuario FROM tipousuario WHERE nombre_tipo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, nombreTipo);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idTipo = rs.getInt("id_tipo_usuario");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener ID de tipo de usuario: " + e.getMessage());
        }
        return idTipo;
    }

    private void Estilo() {
        Font roboto = new Font("Roboto", Font.PLAIN, 14);
        Color fondoSuave = new Color(255, 251, 246);
        Color textoElegante = new Color(102, 51, 0);
        Color doradoClaro = new Color(255, 248, 220);
        Color bordeDorado = new Color(255, 195, 41);
        Color naranjaFuerte = new Color(255, 140, 0);

        getContentPane().setBackground(fondoSuave);
        jPanel1.setBackground(bordeDorado);
        jPanel1.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        LblTitulo.setFont(new Font("Roboto", Font.BOLD, 18));
        LblTitulo.setForeground(Color.WHITE);
        JLabel[] labels = {
            LblCorreo, LblContrasena,
            LblTipoUsuario, LblEstadoCuenta
        };
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);

        }

        JTextField[] campos = {
            TxtCorreo, TxtContrasena
        };
        for (JTextField txt : campos) {
            txt.setFont(roboto);
            txt.setBackground(doradoClaro);
            txt.setForeground(textoElegante);
            txt.setBorder(BorderFactory.createLineBorder(bordeDorado));
        }

        JComboBox<?>[] combos = {CbxTipoUsuario, CbxEstadoCuenta};
        for (JComboBox<?> combo : combos) {
            combo.setFont(roboto);
            combo.setBackground(Color.WHITE);
            combo.setForeground(textoElegante);
            combo.setBorder(BorderFactory.createLineBorder(bordeDorado));
        }

        BtnAgregar.setFont(roboto);
        BtnAgregar.setBackground(naranjaFuerte);
        BtnAgregar.setForeground(Color.WHITE);
        BtnAgregar.setFocusPainted(false);
        BtnAgregar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        BtnCancelar.setFont(roboto);
        BtnCancelar.setBackground(Color.WHITE);
        BtnCancelar.setForeground(naranjaFuerte);
        BtnCancelar.setFocusPainted(false);
        BtnCancelar.setBorder(BorderFactory.createLineBorder(naranjaFuerte));
    }

    private String obtenerNombreTipoUsuarioDesdeBD(int idTipo) {
        String nombre = "";
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT nombre_tipo FROM tipousuario WHERE id_tipo_usuario = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, idTipo);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    nombre = rs.getString("nombre_tipo");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener nombre de tipo de usuario: " + e.getMessage());
        }
        return nombre;
    }

    public AgregarUsuarioD(java.awt.Frame parent, boolean modal, Usuario usuario, String modo) {
        super(parent, modal);
        this.usuario = usuario;
        this.modo = modo;
        initComponents();
        Estilo();
        llenarComboTipoUsuario();
        llenarComboEstadoCuenta();

        if (modo.equals("editar") && usuario != null) {
            LblTitulo.setText("Editar usuario");
            BtnAgregar.setText("Guardar");
            TxtCorreo.setText(usuario.getCorreo());
            TxtContrasena.setText(usuario.getContrasena());
            CbxTipoUsuario.setSelectedItem(obtenerNombreTipoUsuarioDesdeBD(usuario.getIdTipoUsuario()));
            CbxEstadoCuenta.setSelectedItem(usuario.getEstadoCuenta());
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

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        LblTitulo = new javax.swing.JLabel();
        LblTipoUsuario = new javax.swing.JLabel();
        BtnAgregar = new javax.swing.JButton();
        BtnCancelar = new javax.swing.JButton();
        LblCorreo = new javax.swing.JLabel();
        LblContrasena = new javax.swing.JLabel();
        TxtCorreo = new javax.swing.JTextField();
        TxtContrasena = new javax.swing.JTextField();
        CbxTipoUsuario = new javax.swing.JComboBox<>();
        CbxEstadoCuenta = new javax.swing.JComboBox<>();
        LblEstadoCuenta = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(253, 178, 65));
        jLabel2.setText("X");

        LblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblTitulo.setText("Agregar usuario");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblTitulo)
                    .addComponent(jLabel2))
                .addGap(33, 33, 33))
        );

        LblTipoUsuario.setText("Tipo de usuario");

        BtnAgregar.setBackground(new java.awt.Color(253, 178, 65));
        BtnAgregar.setForeground(new java.awt.Color(255, 255, 255));
        BtnAgregar.setText("Agregar");
        BtnAgregar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        BtnAgregar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnAgregarMouseClicked(evt);
            }
        });
        BtnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAgregarActionPerformed(evt);
            }
        });

        BtnCancelar.setForeground(new java.awt.Color(178, 119, 31));
        BtnCancelar.setText("Cancelar");
        BtnCancelar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        BtnCancelar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnCancelarMouseClicked(evt);
            }
        });
        BtnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCancelarActionPerformed(evt);
            }
        });

        LblCorreo.setText("Correo");

        LblContrasena.setText("Contraseña");

        TxtCorreo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        TxtContrasena.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        CbxTipoUsuario.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cliente", "Recepcion", "Admin", "Otro" }));
        CbxTipoUsuario.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        CbxEstadoCuenta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        CbxEstadoCuenta.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(253, 178, 65)));

        LblEstadoCuenta.setText("Estado de cuenta");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(LblContrasena)
                    .addComponent(LblCorreo)
                    .addComponent(TxtContrasena, javax.swing.GroupLayout.DEFAULT_SIZE, 279, Short.MAX_VALUE)
                    .addComponent(TxtCorreo)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(CbxTipoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LblTipoUsuario))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblEstadoCuenta)
                            .addComponent(CbxEstadoCuenta, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(BtnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(LblCorreo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TxtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LblContrasena)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TxtContrasena, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblTipoUsuario)
                    .addComponent(LblEstadoCuenta))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(CbxTipoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(CbxEstadoCuenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAgregarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAgregarActionPerformed

    private void BtnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCancelarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarActionPerformed

    private void BtnAgregarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnAgregarMouseClicked

        String correo = TxtCorreo.getText().trim();
        String contrasena = TxtContrasena.getText().trim();
        String tipoSeleccionado = CbxTipoUsuario.getSelectedItem().toString();
        String estadoSeleccionado = CbxEstadoCuenta.getSelectedItem().toString();

        if (!correo.endsWith("@gmail.com")) {
            JOptionPane.showMessageDialog(this, "El correo debe terminar en @gmail.com");
            return;
        }

        if (correo.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor completa todos los campos.");
            return;
        }

        int idTipo = obtenerIdTipoUsuario(tipoSeleccionado);

        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            if (modo.equals("agregar")) {
                String sql = "INSERT INTO usuarios (correo, contrasena, id_tipo_usuario, estado_cuenta) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                    ps.setString(1, correo);
                    ps.setString(2, contrasena);
                    ps.setInt(3, idTipo);
                    ps.setString(4, estadoSeleccionado);
                    int resultado = ps.executeUpdate();
                    if (resultado > 0) {
                        JOptionPane.showMessageDialog(this, "Usuario agregado correctamente.");
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "No se pudo agregar el usuario.");
                    }
                }
            } else if (modo.equals("editar") && usuario != null) {
                String sql = "UPDATE usuarios SET correo = ?, contrasena = ?, id_tipo_usuario = ?, estado_cuenta = ? WHERE id_usuario = ?";
                try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                    ps.setString(1, correo);
                    ps.setString(2, contrasena);
                    ps.setInt(3, idTipo);
                    ps.setString(4, estadoSeleccionado);
                    ps.setInt(5, usuario.getIdUsuario());
                    int resultado = ps.executeUpdate();
                    if (resultado > 0) {
                        JOptionPane.showMessageDialog(this, "Usuario editado correctamente.");
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "No se pudo editar el usuario.");
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }

        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAgregarMouseClicked

    private void BtnCancelarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnCancelarMouseClicked
        dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnAgregar;
    private javax.swing.JButton BtnCancelar;
    private javax.swing.JComboBox<String> CbxEstadoCuenta;
    private javax.swing.JComboBox<String> CbxTipoUsuario;
    private javax.swing.JLabel LblContrasena;
    private javax.swing.JLabel LblCorreo;
    private javax.swing.JLabel LblEstadoCuenta;
    private javax.swing.JLabel LblTipoUsuario;
    private javax.swing.JLabel LblTitulo;
    private javax.swing.JTextField TxtContrasena;
    private javax.swing.JTextField TxtCorreo;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
