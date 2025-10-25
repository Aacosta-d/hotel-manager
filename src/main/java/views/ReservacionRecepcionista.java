/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package views;

import conexion.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author becke
 */
public class ReservacionRecepcionista extends javax.swing.JDialog {

    /**
     * Creates new form ReservacionRecepcionista
     */
    private int idCliente;

    public ReservacionRecepcionista(java.awt.Frame parent, boolean modal, int idCliente) {
        super(parent, modal);
        this.idCliente = idCliente;
        initComponents();
        Estilo();
        JChooserFechaInicio.setDate(new java.util.Date());
        JChooserFechaInicio.setEnabled(false);
    }

    private String obtenerNombreClientePorId(int idCliente) {
        String nombre = "";
        String sql = "SELECT nombre FROM clientes WHERE id_cliente = ? LIMIT 1";

        try (Connection con = Conexion.obtenerConexion("root", "admin"); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nombre = rs.getString("nombre");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al obtener el nombre del cliente.");
        }

        return nombre;
    }

    private void buscarHabitaciones() {
        java.util.Date fechaInicioUtil = JChooserFechaInicio.getDate();
        java.util.Date fechaFinUtil = JChooserFechaFin.getDate();
        String personasStr = TxtNumeroDePersonas.getText().trim();

        if (fechaInicioUtil == null || fechaFinUtil == null || personasStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos.");
            return;
        }

        if (fechaFinUtil.before(fechaInicioUtil)) {
            JOptionPane.showMessageDialog(this, "La fecha de fin no puede ser anterior a la fecha de inicio.");
            return;
        }

        try (Connection con = Conexion.obtenerConexion("root", "admin")) {
            String sql = """
            SELECT h.id_habitacion, h.numero_habitacion, t.nombre_tipo, t.capacidad_maxima, t.precio_base
            FROM habitaciones h
            JOIN tipohabitacion t ON h.id_tipo_habitacion = t.id_tipo_habitacion
            WHERE h.id_habitacion NOT IN (
                SELECT dr.id_habitacion
                FROM detallereservacion dr
                JOIN reservaciones r ON dr.id_reservacion = r.id_reservacion
                WHERE r.estado != 'cancelado'
                AND r.fecha_inicio <= ?  
                AND r.fecha_fin >= ?    
            )
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(fechaFinUtil.getTime()));
            ps.setDate(2, new java.sql.Date(fechaInicioUtil.getTime()));

            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = (DefaultTableModel) JTableHabitaciones.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    false,
                    rs.getInt("id_habitacion"),
                    rs.getString("numero_habitacion"),
                    rs.getString("nombre_tipo"),
                    rs.getInt("capacidad_maxima"),
                    rs.getDouble("precio_base")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar habitaciones: " + e.getMessage());
        }
    }

    private void Estilo() {
        Font roboto = new Font("Roboto", Font.PLAIN, 14);
        Color doradoClaro = new Color(255, 248, 220);
        Color bordeDorado = new Color(255, 195, 41);
        Color naranjaFuerte = new Color(255, 140, 0);
        Color fondoSuave = new Color(255, 250, 240);
        Color textoElegante = new Color(102, 51, 0);

        getContentPane().setBackground(fondoSuave);
        PanelSuperior.setBackground(new Color(255, 195, 41));

        JLabel[] etiquetas = {
            LblFechaInicio, LblFechaFinalizacion, LblPersonas, jLabel4
        };
        for (JLabel etiqueta : etiquetas) {
            etiqueta.setFont(roboto);
            etiqueta.setForeground(textoElegante);
        }

        jLabel4.setFont(new Font("Roboto", Font.BOLD, 22));

        TxtNumeroDePersonas.setFont(roboto);
        TxtNumeroDePersonas.setBackground(doradoClaro);
        TxtNumeroDePersonas.setForeground(textoElegante);
        TxtNumeroDePersonas.setBorder(BorderFactory.createLineBorder(bordeDorado, 1, true));

        JChooserFechaInicio.setFont(roboto);
        JChooserFechaInicio.setBackground(doradoClaro);
        JChooserFechaInicio.setOpaque(false);
        JChooserFechaInicio.setBorder(BorderFactory.createLineBorder(bordeDorado, 1, true));

        JChooserFechaFin.setFont(roboto);
        JChooserFechaFin.setBackground(doradoClaro);
        JChooserFechaFin.setOpaque(false);
        JChooserFechaFin.setBorder(BorderFactory.createLineBorder(bordeDorado, 1, true));

        JButton[] botones = {BtnContinuar, BtnVolver, BtnVerHabitaciones};
        for (JButton boton : botones) {
            boton.setFont(roboto);
            boton.setBackground(naranjaFuerte);
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            boton.putClientProperty("JButton.buttonType", "roundRect");
        }

        JTableHabitaciones.setFont(roboto);
        JTableHabitaciones.setRowHeight(25);
        JTableHabitaciones.setSelectionBackground(new Color(255, 230, 180));
        JTableHabitaciones.setGridColor(bordeDorado);
    }

    private void abrirTicket() {
        java.util.Date fechaInicio = JChooserFechaInicio.getDate();
        java.util.Date fechaFin = JChooserFechaFin.getDate();
        String personasStr = TxtNumeroDePersonas.getText().trim();

        if (fechaInicio == null || fechaFin == null || personasStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos.");
            return;
        }

        if (fechaFin.before(fechaInicio)) {
            JOptionPane.showMessageDialog(this, "La fecha de fin no puede ser anterior a la fecha de inicio.");
            return;
        }

        List<Object[]> habitacionesSeleccionadas = new ArrayList<>();
        int capacidadTotal = 0;

        for (int i = 0; i < JTableHabitaciones.getRowCount(); i++) {
            Boolean seleccionado = (Boolean) JTableHabitaciones.getValueAt(i, 0);
            if (Boolean.TRUE.equals(seleccionado)) {
                Object[] fila = {
                    JTableHabitaciones.getValueAt(i, 1),
                    JTableHabitaciones.getValueAt(i, 2),
                    JTableHabitaciones.getValueAt(i, 3),
                    JTableHabitaciones.getValueAt(i, 4),
                    JTableHabitaciones.getValueAt(i, 5)
                };
                habitacionesSeleccionadas.add(fila);
                capacidadTotal += Integer.parseInt(JTableHabitaciones.getValueAt(i, 4).toString());
            }
        }

        if (habitacionesSeleccionadas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona al menos una habitación.");
            return;
        }

        int numeroPersonas = Integer.parseInt(personasStr);
        if (capacidadTotal < numeroPersonas) {
            JOptionPane.showMessageDialog(this, "La capacidad seleccionada no cubre a " + numeroPersonas + " personas.");
            return;
        }

        Ticket ticket = new Ticket(null, true,
                obtenerNombreClientePorId(this.idCliente),
                this.idCliente,
                fechaInicio,
                fechaFin,
                numeroPersonas,
                habitacionesSeleccionadas
        );
        ticket.setLocationRelativeTo(null);
        ticket.setVisible(true);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        JTableHabitaciones = new javax.swing.JTable();
        PanelSuperior = new javax.swing.JPanel();
        JChooserFechaInicio = new com.toedter.calendar.JDateChooser();
        JChooserFechaFin = new com.toedter.calendar.JDateChooser();
        TxtNumeroDePersonas = new javax.swing.JTextField();
        BtnVerHabitaciones = new javax.swing.JButton();
        LblFechaInicio = new javax.swing.JLabel();
        LblFechaFinalizacion = new javax.swing.JLabel();
        LblPersonas = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        BtnContinuar = new javax.swing.JButton();
        BtnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JTableHabitaciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Seleccionar", "Id", "Numero", "Tipo", "Capacidad", "Precio"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                true, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        JTableHabitaciones.setToolTipText("");
        jScrollPane1.setViewportView(JTableHabitaciones);

        TxtNumeroDePersonas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtNumeroDePersonasActionPerformed(evt);
            }
        });

        BtnVerHabitaciones.setText("Ver habitaciones");
        BtnVerHabitaciones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnVerHabitacionesMouseClicked(evt);
            }
        });

        LblFechaInicio.setText("Fecha de Inicio");

        LblFechaFinalizacion.setText("Fecha de finalizacion");

        LblPersonas.setText("Personas");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel4.setText("Reservacion");

        javax.swing.GroupLayout PanelSuperiorLayout = new javax.swing.GroupLayout(PanelSuperior);
        PanelSuperior.setLayout(PanelSuperiorLayout);
        PanelSuperiorLayout.setHorizontalGroup(
            PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelSuperiorLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelSuperiorLayout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(PanelSuperiorLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblFechaInicio)
                            .addComponent(JChooserFechaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 57, Short.MAX_VALUE)
                        .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblFechaFinalizacion)
                            .addComponent(JChooserFechaFin, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(81, 81, 81)
                        .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(PanelSuperiorLayout.createSequentialGroup()
                                .addComponent(TxtNumeroDePersonas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(99, 99, 99)
                                .addComponent(BtnVerHabitaciones))
                            .addComponent(LblPersonas))
                        .addGap(48, 48, 48))))
        );
        PanelSuperiorLayout.setVerticalGroup(
            PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelSuperiorLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelSuperiorLayout.createSequentialGroup()
                        .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LblFechaInicio)
                            .addComponent(LblFechaFinalizacion))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(JChooserFechaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(JChooserFechaFin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelSuperiorLayout.createSequentialGroup()
                        .addComponent(LblPersonas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnVerHabitaciones)
                            .addComponent(TxtNumeroDePersonas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(1, 1, 1)))
                .addGap(18, 18, 18))
        );

        BtnContinuar.setText("Continuar");
        BtnContinuar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnContinuarMouseClicked(evt);
            }
        });

        BtnVolver.setText("Volver");
        BtnVolver.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnVolverMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelSuperior, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 591, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(90, 90, 90))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(65, 65, 65)
                .addComponent(BtnVolver)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtnContinuar)
                .addGap(65, 65, 65))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(PanelSuperior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnContinuar)
                    .addComponent(BtnVolver))
                .addGap(32, 32, 32))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TxtNumeroDePersonasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNumeroDePersonasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNumeroDePersonasActionPerformed

    private void BtnVerHabitacionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnVerHabitacionesMouseClicked
        buscarHabitaciones();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnVerHabitacionesMouseClicked

    private void BtnContinuarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnContinuarMouseClicked
        abrirTicket();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnContinuarMouseClicked

    private void BtnVolverMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnVolverMouseClicked
        this.dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnVolverMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnContinuar;
    private javax.swing.JButton BtnVerHabitaciones;
    private javax.swing.JButton BtnVolver;
    private com.toedter.calendar.JDateChooser JChooserFechaFin;
    private com.toedter.calendar.JDateChooser JChooserFechaInicio;
    private javax.swing.JTable JTableHabitaciones;
    private javax.swing.JLabel LblFechaFinalizacion;
    private javax.swing.JLabel LblFechaInicio;
    private javax.swing.JLabel LblPersonas;
    private javax.swing.JPanel PanelSuperior;
    private javax.swing.JTextField TxtNumeroDePersonas;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
