package views;

import java.sql.*;
import conexion.*;
import javax.swing.JOptionPane;
import models.*;
import java.awt.*;
import javax.swing.*;

public class AgregarEstadoHabitacion extends javax.swing.JDialog {

    private String modo;
    private EstadoHabitacion estadoHabitacion;

    private void llenarComboHabitaciones() {
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_habitacion FROM habitaciones";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            CbxIdHabitacion.removeAllItems();

            while (rs.next()) {
                CbxIdHabitacion.addItem(String.valueOf(rs.getInt("id_habitacion")));
            }

        } catch (Exception e) {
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
        LblTitulo.setFont(new Font("Roboto", Font.BOLD, 16));
        LblTitulo.setForeground(Color.WHITE);

        JLabel[] etiquetas = {LblIdHabitacion, LblEstado, LblFecha};
        for (JLabel lbl : etiquetas) {
            lbl.setFont(roboto);
            lbl.setForeground(textoElegante);
        }

        JComboBox[] combos = {CbxIdHabitacion, CbxEstado};
        for (JComboBox combo : combos) {
            combo.setFont(roboto);
            combo.setBackground(Color.WHITE);
            combo.setForeground(textoElegante);
            combo.setBorder(BorderFactory.createLineBorder(bordeDorado));
        }

        DChooserFecha.setFont(roboto);
        DChooserFecha.setBackground(doradoClaro);
        DChooserFecha.setForeground(textoElegante);
        DChooserFecha.setOpaque(false);
        DChooserFecha.setBorder(BorderFactory.createLineBorder(bordeDorado));

        if (DChooserFecha.getDateEditor() instanceof JComponent editor) {
            editor.setBackground(Color.WHITE);
            editor.setForeground(textoElegante);
            editor.setFont(roboto);
            editor.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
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

    private void llenarComboEstados() {
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT COLUMN_TYPE "
                    + "FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_SCHEMA = 'hotel' "
                    + "AND TABLE_NAME = 'estadohabitacion' "
                    + "AND COLUMN_NAME = 'estado'";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String enumStr = rs.getString("COLUMN_TYPE");
                enumStr = enumStr.replace("enum(", "")
                        .replace(")", "")
                        .replace("'", "");

                String[] estados = enumStr.split(",");
                CbxEstado.removeAllItems();
                for (String estado : estados) {
                    CbxEstado.addItem(estado.trim());
                }
                System.out.println("Estados cargados: " + java.util.Arrays.toString(estados));

            } else {
                JOptionPane.showMessageDialog(this, "No se encontró la columna 'estado' en la tabla 'estadohabitacion'.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error SQL al cargar estados: " + e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error inesperado al cargar estados: " + e.getMessage());
        }
    }

    private EstadoHabitacion obtenerEstadoPorId(int idEstado) {
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT * FROM estadohabitacion WHERE id_estado = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idEstado);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int idHabitacion = rs.getInt("id_habitacion");
                Date fecha = rs.getDate("fecha");
                String estado = rs.getString("estado");
                return new EstadoHabitacion(idEstado, idHabitacion, fecha, estado);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al obtener estado: " + e.getMessage());
        }
        return null;
    }

    public AgregarEstadoHabitacion(java.awt.Frame parent, boolean modal, Integer idEstado, String modo) {
        super(parent, modal);
        initComponents();
        Estilo();
        this.modo = modo;

        llenarComboHabitaciones();
        llenarComboEstados();

        if (modo.equals("editar") && idEstado != null) {
            this.estadoHabitacion = obtenerEstadoPorId(idEstado);
            if (estadoHabitacion != null) {
                CbxIdHabitacion.setSelectedItem(String.valueOf(estadoHabitacion.getIdHabitacion()));
                CbxEstado.setSelectedItem(estadoHabitacion.getEstado());
                DChooserFecha.setDate(estadoHabitacion.getFecha());
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        CbxIdHabitacion = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        LblTitulo = new javax.swing.JLabel();
        BtnCancelar = new javax.swing.JButton();
        BtnAgregar = new javax.swing.JButton();
        LblIdHabitacion = new javax.swing.JLabel();
        LblEstado = new javax.swing.JLabel();
        CbxEstado = new javax.swing.JComboBox<>();
        LblFecha = new javax.swing.JLabel();
        DChooserFecha = new com.toedter.calendar.JDateChooser();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        CbxIdHabitacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5" }));
        CbxIdHabitacion.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        LblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblTitulo.setText("Agregar estado");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblTitulo)
                .addContainerGap(235, Short.MAX_VALUE))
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

        LblIdHabitacion.setText("id habitacion");

        LblEstado.setText("Estado");

        CbxEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Disponible", "Ocupada", "Mantenimiento" }));
        CbxEstado.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        LblFecha.setText("Fecha");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblEstado)
                            .addComponent(CbxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(216, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(CbxIdHabitacion, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LblIdHabitacion))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblFecha)
                            .addComponent(DChooserFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(38, 38, 38))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(BtnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(LblIdHabitacion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(CbxIdHabitacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblFecha)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(DChooserFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(44, 44, 44)
                .addComponent(LblEstado)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(CbxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCancelarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarActionPerformed

    private void BtnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAgregarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAgregarActionPerformed

    private void BtnAgregarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnAgregarMouseClicked
        try {
            int idHabitacion = Integer.parseInt(CbxIdHabitacion.getSelectedItem().toString());
            String estado = CbxEstado.getSelectedItem().toString();
            java.util.Date fechaUtil = DChooserFecha.getDate();

            if (fechaUtil == null) {
                JOptionPane.showMessageDialog(this, "Selecciona la fecha.");
                return;
            }

            java.sql.Date fecha = new java.sql.Date(fechaUtil.getTime());

            try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
                if (modo.equals("agregar")) {
                    String sql = "INSERT INTO estadohabitacion (id_habitacion, fecha, estado) VALUES (?, ?, ?)";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setInt(1, idHabitacion);
                    ps.setDate(2, fecha);
                    ps.setString(3, estado);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Estado agregado correctamente.");
                } else if (modo.equals("editar") && estadoHabitacion != null) {
                    String sql = "UPDATE estadohabitacion SET id_habitacion = ?, fecha = ?, estado = ? WHERE id_estado = ?";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setInt(1, idHabitacion);
                    ps.setDate(2, fecha);
                    ps.setString(3, estado);
                    ps.setInt(4, estadoHabitacion.getIdEstado());
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Estado actualizado correctamente.");
                }
                this.dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAgregarMouseClicked

    private void BtnCancelarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnCancelarMouseClicked
        this.dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnAgregar;
    private javax.swing.JButton BtnCancelar;
    private javax.swing.JComboBox<String> CbxEstado;
    private javax.swing.JComboBox<String> CbxIdHabitacion;
    private com.toedter.calendar.JDateChooser DChooserFecha;
    private javax.swing.JLabel LblEstado;
    private javax.swing.JLabel LblFecha;
    private javax.swing.JLabel LblIdHabitacion;
    private javax.swing.JLabel LblTitulo;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
