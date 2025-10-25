package views;

import conexion.*;
import java.awt.*;
import java.util.Calendar;
import javax.swing.JOptionPane;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.JFrame;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author becke
 */
public class Ticket extends javax.swing.JDialog {

    /**
     * Creates new form Ticket
     */
    private java.util.Date fechaInicio;
    private java.util.Date fechaFin;
    private int personas;
    private String nombreCliente;
    private double total;
    private List<Object[]> habitacionesSeleccionadas;
    private int idCliente;

    public Ticket(JFrame parent, boolean modal, String nombreCliente, int idCliente,
            java.util.Date fechaInicio, java.util.Date fechaFin, int personas, List<Object[]> habitacionesSeleccionadas) {
        super(parent, modal);
        this.idCliente = idCliente;
        initComponents();
        Estilo();

        this.nombreCliente = nombreCliente;
        this.fechaInicio = ajustarFechaInicio(fechaInicio);
        this.fechaFin = ajustarFechaFin(fechaFin);
        this.personas = personas;
        this.habitacionesSeleccionadas = habitacionesSeleccionadas;

        cargarDatos();
    }

    private void Estilo() {
        Font roboto = new Font("Roboto", Font.PLAIN, 14);
        Color doradoClaro = new Color(255, 248, 220);
        Color bordeDorado = new Color(255, 195, 41);
        Color naranjaFuerte = new Color(255, 140, 0);
        Color fondoSuave = new Color(255, 250, 240);
        Color textoElegante = new Color(102, 51, 0);

        getContentPane().setBackground(fondoSuave);

        Titulo.setFont(new Font("Roboto", Font.BOLD, 22));
        Titulo.setForeground(textoElegante);

        JLabel[] etiquetas = {
            LblTituloCliente, LblTituloFechaInicio, LblTituloFechaFin,
            LblTituloNoches, LblTituloPersonas, LblTituloHabitaciones,
            LblTituloTotal, LblNombreClienteBD, LblFechaInicioBD,
            LblFechaFinBD, LblNumNoches, LblNumPersonasBD, LblTotalBD
        };
        for (JLabel etiqueta : etiquetas) {
            etiqueta.setFont(roboto);
            etiqueta.setForeground(textoElegante);
        }

        JButton[] botones = {BtnConfirmar, BtnVolver};
        for (JButton boton : botones) {
            boton.setFont(roboto);
            boton.setBackground(naranjaFuerte);
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            boton.putClientProperty("JButton.buttonType", "roundRect");
            boton.setMargin(new Insets(10, 20, 10, 20));
        }

        JTableHabitaciones.setFont(roboto);
        JTableHabitaciones.setRowHeight(25);
        JTableHabitaciones.setSelectionBackground(new Color(255, 230, 180));
        JTableHabitaciones.setGridColor(bordeDorado);
    }

    private String formatearFecha(java.util.Date fecha) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", new java.util.Locale("es", "MX"));
        String resultado = sdf.format(fecha);

        return resultado.substring(0, 1).toUpperCase() + resultado.substring(1);
    }

    private java.util.Date ajustarFechaInicio(java.util.Date fecha) {
        Calendar calFecha = Calendar.getInstance();
        calFecha.setTime(fecha);

        Calendar calHoy = Calendar.getInstance();

        Calendar calFechaSinHora = (Calendar) calFecha.clone();
        calFechaSinHora.set(Calendar.HOUR_OF_DAY, 0);
        calFechaSinHora.set(Calendar.MINUTE, 0);
        calFechaSinHora.set(Calendar.SECOND, 0);
        calFechaSinHora.set(Calendar.MILLISECOND, 0);

        Calendar calHoySinHora = (Calendar) calHoy.clone();
        calHoySinHora.set(Calendar.HOUR_OF_DAY, 0);
        calHoySinHora.set(Calendar.MINUTE, 0);
        calHoySinHora.set(Calendar.SECOND, 0);
        calHoySinHora.set(Calendar.MILLISECOND, 0);

        if (calFechaSinHora.equals(calHoySinHora)) {
            return calHoy.getTime();
        }

        calFecha.set(Calendar.HOUR_OF_DAY, 12);
        calFecha.set(Calendar.MINUTE, 0);
        calFecha.set(Calendar.SECOND, 0);
        calFecha.set(Calendar.MILLISECOND, 0);
        return calFecha.getTime();
    }

    private java.util.Date ajustarFechaFin(java.util.Date fecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        cal.set(Calendar.HOUR_OF_DAY, 11);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private void cargarDatos() {
        LblNombreClienteBD.setText(nombreCliente);
        LblFechaInicioBD.setText(formatearFecha(fechaInicio));
        LblFechaFinBD.setText(formatearFecha(fechaFin));
        LblNumPersonasBD.setText(String.valueOf(personas));

        int noches = obtenerNochesDesdeBD(fechaInicio, fechaFin);
        LblNumNoches.setText(String.valueOf(noches));

        double total = 0;
        DefaultTableModel modelo = (DefaultTableModel) JTableHabitaciones.getModel();
        modelo.setRowCount(0);

        for (Object[] hab : habitacionesSeleccionadas) {
            modelo.addRow(new Object[]{
                hab[1],
                hab[2],
                hab[3],
                hab[4]
            });
            total += Double.parseDouble(hab[4].toString()) * noches;
        }

        LblTotalBD.setText("$" + total);
        this.total = total;
    }

    private int obtenerNochesDesdeBD(java.util.Date fechaInicio, java.util.Date fechaFin) {
        int noches = 1;
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT CalcularNoches(?, ?) AS noches";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setTimestamp(1, new java.sql.Timestamp(fechaInicio.getTime()));
            ps.setTimestamp(2, new java.sql.Timestamp(fechaFin.getTime()));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                noches = rs.getInt("noches");
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al calcular noches: " + e.getMessage());
        }
        return noches;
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
        jTable1 = new javax.swing.JTable();
        Titulo = new javax.swing.JLabel();
        LblTituloCliente = new javax.swing.JLabel();
        LblNombreClienteBD = new javax.swing.JLabel();
        LblTituloFechaInicio = new javax.swing.JLabel();
        LblFechaInicioBD = new javax.swing.JLabel();
        LblTituloFechaFin = new javax.swing.JLabel();
        LblFechaFinBD = new javax.swing.JLabel();
        LblTituloNoches = new javax.swing.JLabel();
        LblNumNoches = new javax.swing.JLabel();
        LblTituloPersonas = new javax.swing.JLabel();
        LblNumPersonasBD = new javax.swing.JLabel();
        LblTituloHabitaciones = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        JTableHabitaciones = new javax.swing.JTable();
        LblTituloTotal = new javax.swing.JLabel();
        LblTotalBD = new javax.swing.JLabel();
        BtnConfirmar = new javax.swing.JButton();
        BtnVolver = new javax.swing.JButton();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        Titulo.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        Titulo.setText("Ticket de reserva");

        LblTituloCliente.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        LblTituloCliente.setText("Cliente");

        LblNombreClienteBD.setText("NombreClienteBD");

        LblTituloFechaInicio.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        LblTituloFechaInicio.setText("Fecha de inicio");

        LblFechaInicioBD.setText("FechanicioBD");

        LblTituloFechaFin.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        LblTituloFechaFin.setText("Fecha de finalizacion");

        LblFechaFinBD.setText("FechaFinBD");

        LblTituloNoches.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        LblTituloNoches.setText("Noches");

        LblNumNoches.setText("NochesBD");

        LblTituloPersonas.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        LblTituloPersonas.setText("Personas");

        LblNumPersonasBD.setText("NumPersonas");

        LblTituloHabitaciones.setText("Habitaciones");

        JTableHabitaciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Numero", "Habitacion", "Capacidad", "Precio"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(JTableHabitaciones);

        LblTituloTotal.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblTituloTotal.setText("Total");

        LblTotalBD.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LblTotalBD.setText("CantidadTotal");

        BtnConfirmar.setText("Confirmar");
        BtnConfirmar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnConfirmarMouseClicked(evt);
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
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblTituloHabitaciones)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(Titulo)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblTituloCliente)
                            .addComponent(LblNombreClienteBD)
                            .addComponent(LblTituloPersonas)
                            .addComponent(LblNumPersonasBD))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblFechaInicioBD)
                            .addComponent(LblTituloFechaFin)
                            .addComponent(LblTituloFechaInicio)
                            .addComponent(LblFechaFinBD)
                            .addComponent(LblTituloNoches)
                            .addComponent(LblNumNoches))
                        .addGap(72, 72, 72))))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 19, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(BtnVolver)
                            .addComponent(LblTituloTotal))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(BtnConfirmar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(LblTotalBD, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                        .addGap(43, 43, 43))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Titulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblTituloCliente)
                    .addComponent(LblTituloFechaInicio))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblFechaInicioBD, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(LblNombreClienteBD))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblTituloFechaFin)
                    .addComponent(LblTituloPersonas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblFechaFinBD)
                    .addComponent(LblNumPersonasBD))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LblTituloNoches)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LblNumNoches)
                .addGap(18, 18, 18)
                .addComponent(LblTituloHabitaciones)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblTituloTotal)
                    .addComponent(LblTotalBD))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnVolver)
                    .addComponent(BtnConfirmar))
                .addGap(27, 27, 27))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnConfirmarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnConfirmarMouseClicked
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            con.setAutoCommit(false);

            Timestamp fechaInicioSQL = new Timestamp(fechaInicio.getTime());
            Timestamp fechaFinSQL = new Timestamp(fechaFin.getTime());

            String sqlReserva = "INSERT INTO reservaciones (id_cliente, fecha_inicio, fecha_fin, numero_personas, total, estado, fecha_reservacion) VALUES (?, ?, ?, ?, ?, 'en espera', NOW())";
            PreparedStatement ps = con.prepareStatement(sqlReserva, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idCliente);
            ps.setTimestamp(2, fechaInicioSQL);
            ps.setTimestamp(3, fechaFinSQL);
            ps.setInt(4, personas);
            ps.setDouble(5, total);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            int idReservacion = -1;
            if (rs.next()) {
                idReservacion = rs.getInt(1);
            }

            if (idReservacion == -1) {
                con.rollback();
                JOptionPane.showMessageDialog(this, "Error al generar la reservación.");
                return;
            }

            String sqlDetalle = "INSERT INTO detallereservacion (id_reservacion, id_habitacion) VALUES (?, ?)";
            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            for (Object[] hab : habitacionesSeleccionadas) {
                psDetalle.setInt(1, idReservacion);
                psDetalle.setInt(2, Integer.parseInt(hab[0].toString()));
                psDetalle.addBatch();
            }
            psDetalle.executeBatch();

            String sqlEstado = "INSERT INTO estadohabitacion (id_habitacion, fecha, estado) VALUES (?, ?, 'reservada')";
            PreparedStatement psEstado = con.prepareStatement(sqlEstado);

            Calendar fechaActual = Calendar.getInstance();
            fechaActual.setTime(fechaInicio);
            Calendar fin = Calendar.getInstance();
            fin.setTime(fechaFin);

            while (!fechaActual.after(fin)) {
                for (Object[] hab : habitacionesSeleccionadas) {
                    psEstado.setInt(1, Integer.parseInt(hab[0].toString()));
                    psEstado.setDate(2, new java.sql.Date(fechaActual.getTimeInMillis()));
                    psEstado.addBatch();
                }
                fechaActual.add(Calendar.DATE, 1);
            }
            psEstado.executeBatch();

            con.commit();
            JOptionPane.showMessageDialog(this, "¡Reservación realizada con éxito!");
            this.dispose();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar la reservación: " + e.getMessage());
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnConfirmarMouseClicked

    private void BtnVolverMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnVolverMouseClicked
        this.dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnVolverMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnConfirmar;
    private javax.swing.JButton BtnVolver;
    private javax.swing.JTable JTableHabitaciones;
    private javax.swing.JLabel LblFechaFinBD;
    private javax.swing.JLabel LblFechaInicioBD;
    private javax.swing.JLabel LblNombreClienteBD;
    private javax.swing.JLabel LblNumNoches;
    private javax.swing.JLabel LblNumPersonasBD;
    private javax.swing.JLabel LblTituloCliente;
    private javax.swing.JLabel LblTituloFechaFin;
    private javax.swing.JLabel LblTituloFechaInicio;
    private javax.swing.JLabel LblTituloHabitaciones;
    private javax.swing.JLabel LblTituloNoches;
    private javax.swing.JLabel LblTituloPersonas;
    private javax.swing.JLabel LblTituloTotal;
    private javax.swing.JLabel LblTotalBD;
    private javax.swing.JLabel Titulo;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
