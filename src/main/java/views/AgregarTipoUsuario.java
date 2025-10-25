package views;

import java.sql.*;
import conexion.*;
import models.*;
import java.awt.*;
import javax.swing.*;

public class AgregarTipoUsuario extends javax.swing.JDialog {

    /**
     * Creates new form AgregarTipoUsuario
     */
    private String modo;
    private models.TipoUsuario tipoUsuario;

    public AgregarTipoUsuario(java.awt.Frame parent, boolean modal, TipoUsuario tipoUsuario, String modo) {
        super(parent, modal);
        initComponents();
        Estilo();
        this.modo = modo;
        this.tipoUsuario = tipoUsuario;

        if (modo.equals("editar") && tipoUsuario != null) {
            TxtNombre.setText(tipoUsuario.getNombreTipo());
            TxtDescripcion.setText(tipoUsuario.getDescripcion());
            LblTitulo.setText("Editar tipo de usuario");
        } else {
            LblTitulo.setText("Agregar tipo de usuario");
        }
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

        LblTitulo.setFont(new Font("Roboto", Font.BOLD, 16));
        LblTitulo.setForeground(Color.WHITE);
        JLabel[] labels = {LblNombre, LblDescripcion};
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);
        }

        JTextField[] campos = {
            TxtNombre, TxtDescripcion
        };
        for (JTextField txt : campos) {
            txt.setFont(roboto);
            txt.setBackground(doradoClaro);
            txt.setForeground(textoElegante);
            txt.setBorder(BorderFactory.createLineBorder(bordeDorado));
        }

        BtnGuardar.setFont(roboto);
        BtnGuardar.setBackground(naranjaFuerte);
        BtnGuardar.setForeground(Color.WHITE);
        BtnGuardar.setFocusPainted(false);
        BtnGuardar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        BtnCancelar.setFont(roboto);
        BtnCancelar.setBackground(Color.WHITE);
        BtnCancelar.setForeground(naranjaFuerte);
        BtnCancelar.setFocusPainted(false);
        BtnCancelar.setBorder(BorderFactory.createLineBorder(naranjaFuerte));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        LblDescripcion = new javax.swing.JLabel();
        TxtNombre = new javax.swing.JTextField();
        TxtDescripcion = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        LblTitulo = new javax.swing.JLabel();
        BtnCancelar = new javax.swing.JButton();
        BtnGuardar = new javax.swing.JButton();
        LblNombre = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        LblDescripcion.setText("Descripcion");

        TxtNombre.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        TxtNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtNombreActionPerformed(evt);
            }
        });

        TxtDescripcion.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        LblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblTitulo.setText("Editar tipo de usuario");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblTitulo)
                .addContainerGap(185, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LblTitulo)
                .addGap(33, 33, 33))
        );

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

        BtnGuardar.setBackground(new java.awt.Color(253, 178, 65));
        BtnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        BtnGuardar.setText("Guardar");
        BtnGuardar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        BtnGuardar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnGuardarMouseClicked(evt);
            }
        });
        BtnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnGuardarActionPerformed(evt);
            }
        });

        LblNombre.setText("Nombre");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(123, Short.MAX_VALUE)
                .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(TxtDescripcion)
                    .addComponent(TxtNombre)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblDescripcion)
                            .addComponent(LblNombre))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LblNombre)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TxtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49)
                .addComponent(LblDescripcion)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TxtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TxtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNombreActionPerformed

    private void BtnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCancelarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarActionPerformed

    private void BtnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnGuardarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnGuardarActionPerformed

    private void BtnGuardarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnGuardarMouseClicked
        String nombre = TxtNombre.getText();
        String descripcion = TxtDescripcion.getText();

        try (Connection con = conexion.Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            if (modo.equals("agregar")) {
                String sql = "INSERT INTO tipousuario (nombre_tipo, descripcion) VALUES (?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nombre);
                ps.setString(2, descripcion);
                ps.executeUpdate();
                javax.swing.JOptionPane.showMessageDialog(this, "Tipo de usuario agregado.");
            } else if (modo.equals("editar") && tipoUsuario != null) {
                String sql = "UPDATE tipousuario SET nombre_tipo = ?, descripcion = ? WHERE id_tipo_usuario = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nombre);
                ps.setString(2, descripcion);
                ps.setInt(3, tipoUsuario.getIdTipoUsuario());
                ps.executeUpdate();
                javax.swing.JOptionPane.showMessageDialog(this, "Tipo de usuario actualizado.");
            }
            this.dispose();
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnGuardarMouseClicked

    private void BtnCancelarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnCancelarMouseClicked
        this.dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnCancelar;
    private javax.swing.JButton BtnGuardar;
    private javax.swing.JLabel LblDescripcion;
    private javax.swing.JLabel LblNombre;
    private javax.swing.JLabel LblTitulo;
    private javax.swing.JTextField TxtDescripcion;
    private javax.swing.JTextField TxtNombre;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
