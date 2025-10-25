/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package views;

import java.sql.*;
import conexion.*;
import javax.swing.JOptionPane;
import java.awt.*;
import javax.swing.*;

public class AgregarDetalles extends javax.swing.JDialog {

    /**
     * Creates new form AgregarDetalles
     */
    private String modo;
    private int idReservacion;
    private int idHabitacion;
    private int idReservacionOriginal;
    private int idHabitacionOriginal;

    private void llenarComboReservacion() {
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_reservacion FROM reservaciones";
            try (PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                CbxReservacion.removeAllItems();
                while (rs.next()) {
                    CbxReservacion.addItem(String.valueOf(rs.getInt("id_reservacion")));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar reservaciones: " + e.getMessage());
        }
    }

    private void llenarComboHabitacion() {
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_habitacion FROM habitaciones";
            try (PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                CbxHabitacion.removeAllItems();
                while (rs.next()) {
                    CbxHabitacion.addItem(String.valueOf(rs.getInt("id_habitacion")));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar habitaciones: " + e.getMessage());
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

        LblDetalle.setFont(new Font("Roboto", Font.BOLD, 18));
        LblDetalle.setForeground(Color.WHITE);

        JLabel[] labels = {LblReservacion, LblHabitacion};
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);
            lbl.setForeground(textoElegante);
        }

        JComboBox[] combos = {CbxReservacion, CbxHabitacion};
        for (JComboBox combo : combos) {
            combo.setFont(roboto);
            combo.setBackground(Color.WHITE);
            combo.setForeground(textoElegante);
            combo.setBorder(BorderFactory.createLineBorder(bordeDorado));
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

    private void seleccionarReservacionEnCombo(int id) {
        CbxReservacion.setSelectedItem(String.valueOf(id));
    }

    private void seleccionarHabitacionEnCombo(int id) {
        CbxHabitacion.setSelectedItem(String.valueOf(id));
    }

    private void cargarDetalleDesdeBD() {
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_reservacion, id_habitacion FROM detallereservacion WHERE id_reservacion = ? AND id_habitacion = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idReservacion);
            ps.setInt(2, idHabitacion);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                seleccionarReservacionEnCombo(rs.getInt("id_reservacion"));
                seleccionarHabitacionEnCombo(rs.getInt("id_habitacion"));
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró el detalle con los IDs dados.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar detalle: " + e.getMessage());
        }
    }

    public AgregarDetalles(java.awt.Frame parent, boolean modal, int idReservacion, int idHabitacion, String modo) {
        super(parent, modal);
        initComponents();
        Estilo();
        this.modo = modo;
        this.idReservacion = idReservacion;
        this.idHabitacion = idHabitacion;

        llenarComboReservacion();
        llenarComboHabitacion();

        if ("editar".equals(modo)) {
            cargarDetalleDesdeBD();
            LblDetalle.setText("Editar detalle");
        } else {
            LblDetalle.setText("Agregar detalle");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        LblReservacion = new javax.swing.JLabel();
        CbxReservacion = new javax.swing.JComboBox<>();
        CbxHabitacion = new javax.swing.JComboBox<>();
        BtnCancelar = new javax.swing.JButton();
        BtnGuardar = new javax.swing.JButton();
        LblHabitacion = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        LblDetalle = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        LblReservacion.setText("Id reservacion");

        CbxReservacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5" }));
        CbxReservacion.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        CbxHabitacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5" }));
        CbxHabitacion.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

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

        LblHabitacion.setText("id habitacion");

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        LblDetalle.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblDetalle.setText("Editar detalle");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblDetalle)
                .addContainerGap(210, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LblDetalle)
                .addGap(33, 33, 33))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblReservacion)
                            .addComponent(CbxReservacion, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 71, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblHabitacion)
                            .addComponent(CbxHabitacion, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblReservacion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(CbxReservacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblHabitacion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(CbxHabitacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCancelarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarActionPerformed

    private void BtnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnGuardarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnGuardarActionPerformed

    private void BtnGuardarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnGuardarMouseClicked
        String idReservacionStr = (String) CbxReservacion.getSelectedItem();
        String idHabitacionStr = (String) CbxHabitacion.getSelectedItem();

        if (idReservacionStr == null || idHabitacionStr == null) {
            JOptionPane.showMessageDialog(this, "Selecciona reservación y habitación.");
            return;
        }

        int nuevoIdReservacion = Integer.parseInt(idReservacionStr);
        int nuevoIdHabitacion = Integer.parseInt(idHabitacionStr);

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            if ("agregar".equals(modo)) {
                String sql = "INSERT INTO detallereservacion (id_reservacion, id_habitacion) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, nuevoIdReservacion);
                    ps.setInt(2, nuevoIdHabitacion);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Detalle agregado.");
                }
            } else if ("editar".equals(modo)) {
                String verificar = "SELECT * FROM detallereservacion WHERE id_reservacion = ? AND id_habitacion = ?";
                try (PreparedStatement check = con.prepareStatement(verificar)) {
                    check.setInt(1, idReservacion);
                    check.setInt(2, idHabitacion);
                    ResultSet rs = check.executeQuery();
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this, "No se encontró el registro original para actualizar.");
                        return;
                    }
                }

                String sql = "UPDATE detallereservacion SET id_reservacion = ?, id_habitacion = ? WHERE id_reservacion = ? AND id_habitacion = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, nuevoIdReservacion);
                    ps.setInt(2, nuevoIdHabitacion);
                    ps.setInt(3, idReservacion);
                    ps.setInt(4, idHabitacion);
                    int filasAfectadas = ps.executeUpdate();
                    if (filasAfectadas > 0) {
                        JOptionPane.showMessageDialog(this, "Detalle actualizado.");
                    } else {
                        JOptionPane.showMessageDialog(this, "No se actualizó ningún registro.");
                    }
                }
            }
            this.dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar detalle: " + e.getMessage());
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
    private javax.swing.JComboBox<String> CbxHabitacion;
    private javax.swing.JComboBox<String> CbxReservacion;
    private javax.swing.JLabel LblDetalle;
    private javax.swing.JLabel LblHabitacion;
    private javax.swing.JLabel LblReservacion;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
