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
public class AgregarHabitacion extends javax.swing.JDialog {

    /**
     * Creates new form AgregarHabitacion
     */
    private String modo;
    private models.Habitacion habitacion;

    private void llenarComboTipoHabitacion() {
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT nombre_tipo FROM tipohabitacion";
            try (PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                CbxTipoHabitacion.removeAllItems();
                while (rs.next()) {
                    CbxTipoHabitacion.addItem(rs.getString("nombre_tipo"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar tipos de habitación: " + e.getMessage());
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

        LblTitulo.setFont(new Font("Roboto", Font.BOLD, 18));
        LblTitulo.setForeground(Color.WHITE);
        JLabel[] labels = {LblNumero, LblTipoHabitacion};
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);

        }

        TxtNumero.setFont(roboto);
        TxtNumero.setBackground(doradoClaro);
        TxtNumero.setForeground(textoElegante);
        TxtNumero.setBorder(BorderFactory.createLineBorder(bordeDorado));

        CbxTipoHabitacion.setFont(roboto);
        CbxTipoHabitacion.setBackground(Color.WHITE);
        CbxTipoHabitacion.setForeground(textoElegante);
        CbxTipoHabitacion.setBorder(BorderFactory.createLineBorder(bordeDorado));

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

    private int obtenerIdTipoHabitacion(String nombreTipo) {
        int idTipo = -1;
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_tipo_habitacion FROM tipohabitacion WHERE nombre_tipo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, nombreTipo);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idTipo = rs.getInt("id_tipo_habitacion");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener ID de tipo de habitación: " + e.getMessage());
        }
        return idTipo;
    }

    private String obtenerNombreTipoHabitacion(int idTipo) {
        String nombre = null;
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT nombre_tipo FROM tipohabitacion WHERE id_tipo_habitacion = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, idTipo);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    nombre = rs.getString("nombre_tipo");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener nombre de tipo de habitación: " + e.getMessage());
        }
        return nombre;
    }

    private void seleccionarTipoHabitacionEnCombo(int idTipoHabitacion) {
        String nombreTipo = obtenerNombreTipoHabitacion(idTipoHabitacion);
        if (nombreTipo != null) {
            CbxTipoHabitacion.setSelectedItem(nombreTipo);
        }
    }

    public AgregarHabitacion(java.awt.Frame parent, boolean modal, Habitacion habitacion, String modo) {
        super(parent, modal);
        initComponents();
        Estilo();
        this.modo = modo;
        this.habitacion = habitacion;
        llenarComboTipoHabitacion();
        if ("editar".equals(modo) && habitacion != null) {
            TxtNumero.setText(habitacion.getNumeroHabitacion());
            seleccionarTipoHabitacionEnCombo(habitacion.getIdTipoHabitacion());
            LblTitulo.setText("Editar habitación");
        } else {
            LblTitulo.setText("Agregar habitación");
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

        BtnCancelar = new javax.swing.JButton();
        BtnGuardar = new javax.swing.JButton();
        LblTipoHabitacion = new javax.swing.JLabel();
        LblNumero = new javax.swing.JLabel();
        TxtNumero = new javax.swing.JTextField();
        CbxTipoHabitacion = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        LblTitulo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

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

        LblTipoHabitacion.setText("Tipo de habitacion");

        LblNumero.setText("Numero");

        TxtNumero.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        TxtNumero.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtNumeroActionPerformed(evt);
            }
        });

        CbxTipoHabitacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Suite", "Normal", "Doble", " " }));
        CbxTipoHabitacion.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        CbxTipoHabitacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CbxTipoHabitacionActionPerformed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        LblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblTitulo.setText("Editar habitaciones");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblTitulo)
                .addContainerGap(195, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LblTitulo)
                .addGap(33, 33, 33))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblNumero)
                    .addComponent(TxtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(46, 46, 46)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(LblTipoHabitacion)
                    .addComponent(CbxTipoHabitacion, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(54, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblNumero)
                    .addComponent(LblTipoHabitacion))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TxtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(CbxTipoHabitacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 35, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCancelarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarActionPerformed

    private void BtnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnGuardarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnGuardarActionPerformed

    private void TxtNumeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNumeroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNumeroActionPerformed

    private void CbxTipoHabitacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CbxTipoHabitacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CbxTipoHabitacionActionPerformed

    private void BtnGuardarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnGuardarMouseClicked
        String numeroHabitacion = TxtNumero.getText().trim();
        String nombreTipo = (String) CbxTipoHabitacion.getSelectedItem();

        if (numeroHabitacion.isEmpty() || nombreTipo == null) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos.");
            return;
        }

        int idTipoHabitacion = obtenerIdTipoHabitacion(nombreTipo);

        if (idTipoHabitacion == -1) {
            JOptionPane.showMessageDialog(this, "Tipo de habitación inválido.");
            return;
        }

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            if ("agregar".equals(modo)) {
                String sql = "INSERT INTO habitaciones (numero_habitacion, id_tipo_habitacion) VALUES (?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, numeroHabitacion);
                ps.setInt(2, idTipoHabitacion);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Habitación agregada.");
            } else if ("editar".equals(modo) && habitacion != null) {
                String sql = "UPDATE habitaciones SET numero_habitacion = ?, id_tipo_habitacion = ? WHERE id_habitacion = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, numeroHabitacion);
                ps.setInt(2, idTipoHabitacion);
                ps.setInt(3, habitacion.getIdHabitacion());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Habitación actualizada.");
            }
            this.dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar habitación: " + e.getMessage());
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
    private javax.swing.JComboBox<String> CbxTipoHabitacion;
    private javax.swing.JLabel LblNumero;
    private javax.swing.JLabel LblTipoHabitacion;
    private javax.swing.JLabel LblTitulo;
    private javax.swing.JTextField TxtNumero;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
