/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package views;

import conexion.*;
import java.awt.*;
import java.sql.*;
import javax.swing.*;

/**
 *
 * @author becke
 */
public class AgregarCliente extends javax.swing.JDialog {

    /**
     * Creates new form AgregarCliente
     */
    private Cliente cliente;
    private String modo;
    private int idCliente;

    public AgregarCliente(java.awt.Frame parent, boolean modal, int idCliente, String modo) {
        super(parent, modal);
        initComponents();
        Estilo();
        this.modo = modo;
        this.idCliente = idCliente;

        if (modo.equals("editar")) {
            LblTitulo.setText("Editar cliente");
            BtnAñadir.setText("Guardar");

            try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
                String sql = "SELECT * FROM clientes WHERE id_cliente = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, idCliente);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    TxtNombreCliente.setText(rs.getString("nombre"));
                    TxtTelefono.setText(rs.getString("telefono"));
                    TxtDireccion.setText(rs.getString("direccion"));
                    CbxSexo.setSelectedItem(rs.getString("genero"));
                    DateChooserFechaNac.setDate(rs.getDate("fecha_nacimiento"));
                    int idUsuario = rs.getInt("id_usuario");
                    if (!rs.wasNull()) {
                        TxtIdUsuario.setText(String.valueOf(idUsuario));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error al cargar los datos del cliente.");
                dispose();
            }
        }
    }

    private boolean usuarioExiste(Connection con, int idUsuario) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE id_usuario = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            return rs.next();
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
        jPanel1.setBackground(new Color(255, 195, 41));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        LblTitulo.setFont(new Font("Roboto", Font.BOLD, 18));
        LblTitulo.setForeground(Color.WHITE);

        JLabel[] labels = {
            LblCliente, LblTelefono, LblDireccion, LblGenero,
            LblFechaNac, jLabel1
        };
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);
            lbl.setForeground(textoElegante);
        }

        JTextField[] campos = {
            TxtNombreCliente, TxtTelefono, TxtDireccion, TxtIdUsuario
        };
        for (JTextField txt : campos) {
            txt.setFont(roboto);
            txt.setBackground(doradoClaro);
            txt.setForeground(textoElegante);
            txt.setBorder(BorderFactory.createLineBorder(bordeDorado));
        }

        CbxSexo.setFont(roboto);
        CbxSexo.setBackground(Color.WHITE);
        CbxSexo.setForeground(textoElegante);
        CbxSexo.setBorder(BorderFactory.createLineBorder(bordeDorado));

        DateChooserFechaNac.setFont(roboto);
        DateChooserFechaNac.setBackground(doradoClaro);
        DateChooserFechaNac.setForeground(textoElegante);
        DateChooserFechaNac.setOpaque(false);
        DateChooserFechaNac.setBorder(BorderFactory.createLineBorder(bordeDorado));

        if (DateChooserFechaNac.getDateEditor() instanceof JComponent editor) {
            editor.setBackground(Color.WHITE);
            editor.setForeground(textoElegante);
            editor.setFont(roboto);
            editor.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        }

        BtnAñadir.setFont(roboto);
        BtnAñadir.setBackground(naranjaFuerte);
        BtnAñadir.setForeground(Color.WHITE);
        BtnAñadir.setFocusPainted(false);
        BtnAñadir.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        BtnCancelar.setFont(roboto);
        BtnCancelar.setBackground(Color.WHITE);
        BtnCancelar.setForeground(naranjaFuerte);
        BtnCancelar.setFocusPainted(false);
        BtnCancelar.setBorder(BorderFactory.createLineBorder(naranjaFuerte));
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
        LblTitulo = new javax.swing.JLabel();
        BtnCancelar = new javax.swing.JButton();
        TxtTelefono = new javax.swing.JTextField();
        TxtNombreCliente = new javax.swing.JTextField();
        TxtDireccion = new javax.swing.JTextField();
        DateChooserFechaNac = new com.toedter.calendar.JDateChooser();
        CbxSexo = new javax.swing.JComboBox<>();
        LblTelefono = new javax.swing.JLabel();
        LblGenero = new javax.swing.JLabel();
        LblDireccion = new javax.swing.JLabel();
        LblFechaNac = new javax.swing.JLabel();
        LblCliente = new javax.swing.JLabel();
        BtnAñadir = new javax.swing.JButton();
        TxtIdUsuario = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        LblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblTitulo.setText("Agregar cliente");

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

        CbxSexo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Masculino", "Femenino", "Otro" }));

        LblTelefono.setText("Telefono");

        LblGenero.setText("Genero");

        LblDireccion.setText("Direccion");

        LblFechaNac.setText("Fecha de nacimiento");

        LblCliente.setText("Nombre");

        BtnAñadir.setText("Agregar");
        BtnAñadir.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnAñadirMouseClicked(evt);
            }
        });
        BtnAñadir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAñadirActionPerformed(evt);
            }
        });

        jLabel1.setText("ID Usuario");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(TxtTelefono, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(TxtDireccion))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(LblCliente)
                                    .addComponent(LblTelefono)
                                    .addComponent(LblDireccion)
                                    .addComponent(TxtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(52, 52, 52)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(TxtIdUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(CbxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LblGenero)
                            .addComponent(LblFechaNac)
                            .addComponent(DateChooserFechaNac, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37)
                        .addComponent(BtnAñadir)))
                .addGap(37, 37, 37))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(55, 55, 55)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblCliente)
                    .addComponent(jLabel1))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TxtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TxtIdUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblTelefono)
                    .addComponent(LblGenero))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TxtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(CbxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblDireccion)
                    .addComponent(LblFechaNac))
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(TxtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(DateChooserFechaNac, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 54, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnAñadir)
                    .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnCancelarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnCancelarMouseClicked
        dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarMouseClicked

    private void BtnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCancelarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarActionPerformed

    private void BtnAñadirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAñadirActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAñadirActionPerformed

    private void BtnAñadirMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnAñadirMouseClicked
        String nombreCliente = TxtNombreCliente.getText().trim();
        String telefono = TxtTelefono.getText().trim();
        String direccion = TxtDireccion.getText().trim();
        String sexo = CbxSexo.getSelectedItem().toString();
        java.util.Date fechaNacUtil = DateChooserFechaNac.getDate();
        String idUsuarioText = TxtIdUsuario.getText().trim();

        if (nombreCliente.isEmpty() || telefono.isEmpty() || direccion.isEmpty() || fechaNacUtil == null) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos.");
            return;
        }

        if (!telefono.matches("[0-9]+")) {
            JOptionPane.showMessageDialog(this, "El teléfono debe contener solo números.");
            return;
        }

        java.util.Date hoy = new java.util.Date();
        if (!fechaNacUtil.before(hoy)) {
            JOptionPane.showMessageDialog(this, "La fecha de nacimiento debe ser anterior al día actual.");
            return;
        }

        java.sql.Date fechaNacSql = new java.sql.Date(fechaNacUtil.getTime());

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            if (modo.equals("agregar")) {
                String sqlInsert = """
        INSERT INTO clientes (id_usuario, nombre, telefono, direccion, genero, fecha_nacimiento)
        VALUES (?, ?, ?, ?, ?, ?)
        """;
                PreparedStatement psInsert = con.prepareStatement(sqlInsert);

                int idUsuario = -1;

                if (idUsuarioText.isEmpty()) {
                    psInsert.setNull(1, java.sql.Types.INTEGER);
                } else {
                    try {
                        idUsuario = Integer.parseInt(idUsuarioText);
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this, "El ID de usuario debe ser un número válido.");
                        return;
                    }

                    if (!usuarioExiste(con, idUsuario)) {
                        JOptionPane.showMessageDialog(this, "El ID de usuario ingresado no existe.");
                        return;
                    }

                    psInsert.setInt(1, idUsuario);
                }

                psInsert.setString(2, nombreCliente);
                psInsert.setString(3, telefono);
                psInsert.setString(4, direccion);
                psInsert.setString(5, sexo);
                psInsert.setDate(6, fechaNacSql);
                psInsert.executeUpdate();

                JOptionPane.showMessageDialog(this, "Cliente registrado con éxito.");
            } else if (modo.equals("editar")) {
                String sqlUpdate = """
        UPDATE clientes SET id_usuario = ?, nombre = ?, telefono = ?, direccion = ?, genero = ?, fecha_nacimiento = ?
        WHERE id_cliente = ?
        """;
                PreparedStatement psUpdate = con.prepareStatement(sqlUpdate);

                int idUsuario = -1;

                if (idUsuarioText.isEmpty()) {
                    psUpdate.setNull(1, java.sql.Types.INTEGER);
                } else {
                    try {
                        idUsuario = Integer.parseInt(idUsuarioText);
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this, "El ID de usuario debe ser un número válido.");
                        return;
                    }

                    if (!usuarioExiste(con, idUsuario)) {
                        JOptionPane.showMessageDialog(this, "El ID de usuario ingresado no existe.");
                        return;
                    }

                    psUpdate.setInt(1, idUsuario);
                }

                psUpdate.setString(2, nombreCliente);
                psUpdate.setString(3, telefono);
                psUpdate.setString(4, direccion);
                psUpdate.setString(5, sexo);
                psUpdate.setDate(6, fechaNacSql);
                psUpdate.setInt(7, idCliente);
                psUpdate.executeUpdate();

                JOptionPane.showMessageDialog(this, "Cliente actualizado con éxito.");
            }

            this.dispose();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar los datos del cliente.");
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAñadirMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnAñadir;
    private javax.swing.JButton BtnCancelar;
    private javax.swing.JComboBox<String> CbxSexo;
    private com.toedter.calendar.JDateChooser DateChooserFechaNac;
    private javax.swing.JLabel LblCliente;
    private javax.swing.JLabel LblDireccion;
    private javax.swing.JLabel LblFechaNac;
    private javax.swing.JLabel LblGenero;
    private javax.swing.JLabel LblTelefono;
    private javax.swing.JLabel LblTitulo;
    private javax.swing.JTextField TxtDireccion;
    private javax.swing.JTextField TxtIdUsuario;
    private javax.swing.JTextField TxtNombreCliente;
    private javax.swing.JTextField TxtTelefono;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
