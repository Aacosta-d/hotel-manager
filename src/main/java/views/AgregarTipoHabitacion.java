package views;

import java.sql.*;
import conexion.*;
import javax.swing.JOptionPane;
import models.*;
import java.awt.*;
import javax.swing.*;

public class AgregarTipoHabitacion extends javax.swing.JDialog {

    private TipoHabitacion tipoHabitacion;
    private String modo;

    public AgregarTipoHabitacion(java.awt.Frame parent, boolean modal, TipoHabitacion tipoHabitacion, String modo) {
        super(parent, modal);
        initComponents();
        Estilo();
        TxtNombre.setPreferredSize(new Dimension(100, 18));
        TxtCapacidad.setPreferredSize(new Dimension(100, 18));
        TxtPrecio.setPreferredSize(new Dimension(100, 18));
        TxtDescripcion.setPreferredSize(new Dimension(280, 60));
        this.modo = modo;
        this.tipoHabitacion = tipoHabitacion;

        if (modo.equals("editar") && tipoHabitacion != null) {
            TxtNombre.setText(tipoHabitacion.getNombreTipo());
            TxtCapacidad.setText(String.valueOf(tipoHabitacion.getCapacidadMaxima()));
            TxtPrecio.setText(String.valueOf(tipoHabitacion.getPrecioBase()));
            TxtDescripcion.setText(tipoHabitacion.getDescripcion());
            LblTitulo.setText("Editar tipo de habitación");
        } else {
            LblTitulo.setText("Agregar tipo de habitación");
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
        JLabel[] labels = {LblNombre, LblCapacidad, LblDescripcion, jLabel1};
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);
            lbl.setForeground(lbl == LblTitulo ? Color.WHITE : textoElegante);
        }

        JTextField[] campos = {
            TxtNombre, TxtCapacidad, TxtDescripcion, TxtPrecio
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

        BtnCancelar = new javax.swing.JButton();
        BtnGuardar = new javax.swing.JButton();
        LblNombre = new javax.swing.JLabel();
        LblCapacidad = new javax.swing.JLabel();
        LblDescripcion = new javax.swing.JLabel();
        TxtNombre = new javax.swing.JTextField();
        TxtCapacidad = new javax.swing.JTextField();
        TxtDescripcion = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        LblTitulo = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        TxtPrecio = new javax.swing.JTextField();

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

        LblNombre.setText("Nombre");

        LblCapacidad.setText("Capacidad");

        LblDescripcion.setText("Descripcion");

        TxtNombre.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        TxtNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtNombreActionPerformed(evt);
            }
        });

        TxtCapacidad.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));

        TxtDescripcion.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 178, 65), 1, true));
        TxtDescripcion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtDescripcionActionPerformed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        LblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblTitulo.setText("Editar tipo de habitacion");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblTitulo)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LblTitulo)
                .addGap(33, 33, 33))
        );

        jLabel1.setText("Precio base");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(LblDescripcion)
                            .addComponent(TxtDescripcion))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblNombre)
                            .addComponent(TxtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblCapacidad)
                            .addComponent(TxtCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(94, 94, 94))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(TxtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(103, 103, 103)
                        .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(27, 27, 27)
                        .addComponent(LblNombre)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(TxtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblCapacidad)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(TxtCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                .addComponent(TxtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LblDescripcion)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TxtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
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

    private void TxtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNombreActionPerformed

    private void BtnGuardarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnGuardarMouseClicked
        String nombre = TxtNombre.getText().trim();
        String descripcion = TxtDescripcion.getText().trim();
        String capacidadStr = TxtCapacidad.getText().trim();
        String precioStr = TxtPrecio.getText().trim();

        if (nombre.isEmpty() || capacidadStr.isEmpty() || precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor completa todos los campos obligatorios.");
            return;
        }

        int capacidad;
        double precio;
        try {
            capacidad = Integer.parseInt(capacidadStr);
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Capacidad y precio deben ser números válidos.");
            return;
        }

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            if (modo.equals("agregar")) {
                String sql = "INSERT INTO tipohabitacion (nombre_tipo, capacidad_maxima, precio_base, descripcion) VALUES (?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nombre);
                ps.setInt(2, capacidad);
                ps.setDouble(3, precio);
                ps.setString(4, descripcion);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Tipo de habitación agregado.");
            } else if (modo.equals("editar") && tipoHabitacion != null) {
                String sql = "UPDATE tipohabitacion SET nombre_tipo = ?, capacidad_maxima = ?, precio_base = ?, descripcion = ? WHERE id_tipo_habitacion = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nombre);
                ps.setInt(2, capacidad);
                ps.setDouble(3, precio);
                ps.setString(4, descripcion);
                ps.setInt(5, tipoHabitacion.getIdTipoHabitacion());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Tipo de habitación actualizado.");
            }
            this.dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnGuardarMouseClicked

    private void BtnCancelarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnCancelarMouseClicked
        this.dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarMouseClicked

    private void TxtDescripcionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtDescripcionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtDescripcionActionPerformed

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnCancelar;
    private javax.swing.JButton BtnGuardar;
    private javax.swing.JLabel LblCapacidad;
    private javax.swing.JLabel LblDescripcion;
    private javax.swing.JLabel LblNombre;
    private javax.swing.JLabel LblTitulo;
    private javax.swing.JTextField TxtCapacidad;
    private javax.swing.JTextField TxtDescripcion;
    private javax.swing.JTextField TxtNombre;
    private javax.swing.JTextField TxtPrecio;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
