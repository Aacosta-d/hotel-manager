package views;

import com.toedter.calendar.JDateChooser;
import java.sql.*;
import conexion.*;
import java.awt.*;
import javax.swing.JOptionPane;
import models.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AgregarReservacion extends javax.swing.JDialog {

    private String modo;
    private Reservacion reservacion;
    private ArrayList<Integer> habitacionesOriginales = new ArrayList<>();

    private void guardarDetalleHabitaciones(Connection con, int idReservacion, ArrayList<Integer> habitaciones) throws SQLException {
        ArrayList<Integer> actuales = HabitacionesReservadas(idReservacion);

        for (int idHabitacion : actuales) {
            if (!habitaciones.contains(idHabitacion)) {
                String deleteSQL = "DELETE FROM detallereservacion WHERE id_reservacion = ? AND id_habitacion = ?";
                try (PreparedStatement deletePs = con.prepareStatement(deleteSQL)) {
                    deletePs.setInt(1, idReservacion);
                    deletePs.setInt(2, idHabitacion);
                    deletePs.executeUpdate();
                }
            }
        }

        for (int idHabitacion : habitaciones) {
            if (!actuales.contains(idHabitacion)) {
                String insertSQL = "INSERT INTO detallereservacion (id_reservacion, id_habitacion) VALUES (?, ?)";
                try (PreparedStatement insertPs = con.prepareStatement(insertSQL)) {
                    insertPs.setInt(1, idReservacion);
                    insertPs.setInt(2, idHabitacion);
                    insertPs.executeUpdate();
                }
            }
        }
    }

    private void registrarEstadoHabitaciones(Connection con, int idReservacion, Timestamp fechaInicio, Timestamp fechaFin) {
        String sql = """
            INSERT INTO estadohabitacion (id_habitacion, fecha, estado)
            VALUES (?, ?, 'reservada')
            ON DUPLICATE KEY UPDATE estado = 'reservada'
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ArrayList<Integer> habitaciones = HabitacionesReservadas(idReservacion);

            Calendar inicio = Calendar.getInstance();
            inicio.setTime(new java.util.Date(fechaInicio.getTime()));
            Calendar fin = Calendar.getInstance();
            fin.setTime(new java.util.Date(fechaFin.getTime()));

            for (int idHabitacion : habitaciones) {
                Calendar fechaActual = (Calendar) inicio.clone();
                while (!fechaActual.after(fin)) {
                    ps.setInt(1, idHabitacion);
                    ps.setDate(2, new java.sql.Date(fechaActual.getTimeInMillis()));
                    ps.addBatch();
                    fechaActual.add(Calendar.DATE, 1);
                }
            }
            ps.executeBatch();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar estado habitaciones: " + e.getMessage());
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
        jPanel1.setBackground(fondoSuave);

        LblTitulo.setFont(new Font("Roboto", Font.BOLD, 18));
        LblTitulo.setForeground(textoElegante);

        JLabel[] labels = {
            LblUsuario, LblEstado, LblFechaInicio, LblFechaFinalizacion, LblPersonas
        };
        for (JLabel lbl : labels) {
            lbl.setFont(roboto);
            lbl.setForeground(textoElegante);
        }

        JTextField[] campos = {
            TxtUsuario, TxtNumeroDePersonas
        };
        for (JTextField txt : campos) {
            txt.setFont(roboto);
            txt.setBackground(doradoClaro);
            txt.setForeground(textoElegante);
            txt.setBorder(BorderFactory.createLineBorder(bordeDorado));
        }

        BtnGuardar.setBackground(naranjaFuerte);
        BtnGuardar.setForeground(Color.WHITE);
        BtnGuardar.setFont(roboto);
        BtnGuardar.setFocusPainted(false);
        BtnGuardar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        BtnCancelar.setFont(roboto);
        BtnCancelar.setBackground(Color.WHITE);
        BtnCancelar.setForeground(naranjaFuerte);
        BtnCancelar.setFocusPainted(false);
        BtnCancelar.setBorder(BorderFactory.createLineBorder(naranjaFuerte));

        BtnVerHabitaciones.setBackground(naranjaFuerte);
        BtnVerHabitaciones.setForeground(Color.WHITE);
        BtnVerHabitaciones.setFont(roboto);
        BtnVerHabitaciones.setFocusPainted(false);
        BtnVerHabitaciones.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        CbxEstado.setFont(roboto);
        CbxEstado.setBackground(Color.WHITE);
        CbxEstado.setForeground(textoElegante);
        CbxEstado.setBorder(BorderFactory.createLineBorder(bordeDorado));

        JTableHabitaciones.setFont(roboto);
        JTableHabitaciones.setRowHeight(22);
        JTableHabitaciones.setSelectionBackground(new Color(255, 230, 180));
        JTableHabitaciones.setGridColor(bordeDorado);
        JTableHabitaciones.getTableHeader().setFont(new Font("Roboto", Font.BOLD, 13));
        JTableHabitaciones.getTableHeader().setBackground(new Color(255, 215, 130));
        JTableHabitaciones.getTableHeader().setForeground(textoElegante);

        jScrollPane1.getViewport().setBackground(Color.WHITE);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(bordeDorado));

        JDateChooser[] choosers = {JChooserFechaInicio, JChooserFechaFin};
        for (JDateChooser chooser : choosers) {
            chooser.setFont(roboto);
            chooser.setBackground(doradoClaro);
            chooser.setForeground(textoElegante);
            chooser.setOpaque(false);
            chooser.setBorder(BorderFactory.createLineBorder(bordeDorado));

            if (chooser.getDateEditor() instanceof JComponent) {
                JComponent editor = (JComponent) chooser.getDateEditor();
                editor.setBackground(Color.WHITE);
                editor.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                editor.setFont(roboto);
                editor.setForeground(textoElegante);
            }
        }
    }

    private boolean ValidacionConfirmado(Timestamp fechaInicio, String estado) {
        if ("confirmada".equalsIgnoreCase(estado)) {
            Calendar hoy = Calendar.getInstance();
            hoy.set(Calendar.HOUR_OF_DAY, 0);
            hoy.set(Calendar.MINUTE, 0);
            hoy.set(Calendar.SECOND, 0);
            hoy.set(Calendar.MILLISECOND, 0);

            Calendar inicio = Calendar.getInstance();
            inicio.setTime(new java.util.Date(fechaInicio.getTime()));
            inicio.set(Calendar.HOUR_OF_DAY, 0);
            inicio.set(Calendar.MINUTE, 0);
            inicio.set(Calendar.SECOND, 0);
            inicio.set(Calendar.MILLISECOND, 0);

            return hoy.equals(inicio);
        }
        return true;
    }

    public AgregarReservacion(java.awt.Frame parent, boolean modal, Integer idReservacion, String modo) {
        super(parent, modal);
        initComponents();
        Estilo();
        TxtNumeroDePersonas.setColumns(7);
        this.modo = modo;
        cargarEstados();

        if (modo.equals("editar") && idReservacion != null) {
            this.reservacion = obtenerReservacionPorId(idReservacion);
            habitacionesOriginales = HabitacionesReservadas(idReservacion);
        }

        LblTitulo.setText(modo.equals("editar") ? "Editar Reservación" : "Agregar Reservación");

        if (modo.equals("editar") && reservacion != null) {
            if (modo.equals("editar")) {
                JChooserFechaInicio.setEnabled(false);
                JChooserFechaFin.setEnabled(false);
                BtnVerHabitaciones.setEnabled(false);
                JTableHabitaciones.setEnabled(false);
            }
            JChooserFechaInicio.setDate(new java.util.Date(reservacion.getFechaInicio().getTime()));
            JChooserFechaFin.setDate(new java.util.Date(reservacion.getFechaFin().getTime()));
            TxtNumeroDePersonas.setText(String.valueOf(reservacion.getNumeroPersonas()));
            CbxEstado.setSelectedItem(reservacion.getEstado());
            seleccionarUsuarioPorId(reservacion.getIdUsuario());
            buscarHabitaciones();

        }
    }

    private Timestamp ajustarFechaInicio(java.util.Date fecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return new Timestamp(cal.getTimeInMillis());
    }

    private Timestamp ajustarFechaFin(java.util.Date fecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        cal.set(Calendar.HOUR_OF_DAY, 11);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return new Timestamp(cal.getTimeInMillis());
    }

    private void cargarEstados() {
        CbxEstado.removeAllItems();
        CbxEstado.addItem("en espera");
        CbxEstado.addItem("confirmada");
        CbxEstado.addItem("cancelado");
        CbxEstado.addItem("finalizada");
    }

    private void seleccionarUsuarioPorId(int id) {
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT nombre FROM clientes WHERE id_cliente = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                TxtUsuario.setText(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener nombre del usuario: " + e.getMessage());
        }
    }

    private Reservacion obtenerReservacionPorId(int idReservacion) {
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT * FROM reservaciones WHERE id_reservacion = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idReservacion);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Reservacion(
                        rs.getInt("id_reservacion"),
                        rs.getInt("id_cliente"),
                        rs.getTimestamp("fecha_reservacion"),
                        rs.getTimestamp("fecha_inicio"),
                        rs.getTimestamp("fecha_fin"),
                        rs.getInt("numero_personas"),
                        rs.getString("estado"),
                        rs.getDouble("total")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener reservación: " + e.getMessage());
        }
        return null;
    }

    private ArrayList<Integer> HabitacionesReservadas(int idReservacion) {
        ArrayList<Integer> lista = new ArrayList<>();
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_habitacion FROM detallereservacion WHERE id_reservacion = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idReservacion);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(rs.getInt("id_habitacion"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener habitaciones: " + e.getMessage());
        }
        return lista;
    }

    private void buscarHabitaciones() {
        DefaultTableModel modelo = (DefaultTableModel) JTableHabitaciones.getModel();
        modelo.setRowCount(0);

        if (JChooserFechaInicio.getDate() == null || JChooserFechaFin.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Selecciona las fechas.");
            return;
        }

        Timestamp fechaInicio = ajustarFechaInicio(JChooserFechaInicio.getDate());
        Timestamp fechaFin = ajustarFechaFin(JChooserFechaFin.getDate());
        Timestamp hoy = new Timestamp(System.currentTimeMillis());

        if (modo.equals("agregar") && fechaInicio.before(hoy)) {
            JOptionPane.showMessageDialog(this, "La fecha de inicio no puede ser antes del día actual.");
            return;
        }
        if (fechaFin.before(fechaInicio)) {
            JOptionPane.showMessageDialog(this, "La fecha de fin no puede ser anterior a la fecha de inicio.");
            return;
        }

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = """
                SELECT h.id_habitacion, h.numero_habitacion, t.nombre_tipo, t.capacidad_maxima, t.precio_base
                FROM habitaciones h
                JOIN tipohabitacion t ON h.id_tipo_habitacion = t.id_tipo_habitacion
                WHERE h.id_habitacion NOT IN (
                    SELECT dr.id_habitacion
                    FROM detallereservacion dr
                    JOIN reservaciones r ON dr.id_reservacion = r.id_reservacion
                    WHERE r.estado != 'cancelado'
                      AND r.fecha_inicio < ? AND r.fecha_fin > ?
                )
                OR h.id_habitacion IN (
                    SELECT dr.id_habitacion FROM detallereservacion dr
                    WHERE dr.id_reservacion = ?
                )
                """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setTimestamp(1, fechaFin);
            ps.setTimestamp(2, fechaInicio);
            ps.setInt(3, reservacion != null ? reservacion.getIdReservacion() : -1);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int idHabitacion = rs.getInt("id_habitacion");
                boolean seleccionada = habitacionesOriginales.contains(idHabitacion);
                modelo.addRow(new Object[]{
                    seleccionada,
                    idHabitacion,
                    rs.getString("numero_habitacion"),
                    rs.getString("nombre_tipo"),
                    rs.getInt("capacidad_maxima"),
                    rs.getDouble("precio_base")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al buscar habitaciones: " + e.getMessage());
        }
    }

    private void guardarReservacion() {
        try {
            if (JChooserFechaInicio.getDate() == null || JChooserFechaFin.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Selecciona las fechas.");
                return;
            }

            Timestamp fechaInicio = ajustarFechaInicio(JChooserFechaInicio.getDate());
            Timestamp fechaFin = ajustarFechaFin(JChooserFechaFin.getDate());
            Timestamp hoy = new Timestamp(System.currentTimeMillis());

            if (modo.equals("agregar") && fechaInicio.before(hoy)) {
                JOptionPane.showMessageDialog(this, "La fecha de inicio no puede ser antes del día actual.");
                return;
            }
            if (fechaFin.before(fechaInicio)) {
                JOptionPane.showMessageDialog(this, "La fecha de fin no puede ser antes que la fecha de inicio.");
                return;
            }

            String nombreIngresado = TxtUsuario.getText().trim();
            if (nombreIngresado.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingresa el nombre del cliente.");
                return;
            }

            int idCliente = -1;
            try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
                String sql = """
                    SELECT c.id_cliente
                    FROM clientes c
                    JOIN usuarios u ON c.id_usuario = u.id_usuario
                    WHERE u.estado_cuenta = 'activa' AND c.nombre = ?
                """;
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nombreIngresado);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idCliente = rs.getInt("id_cliente");
                } else {
                    JOptionPane.showMessageDialog(this, "El nombre del cliente ingresado no es válido o no está activo.");
                    return;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al validar el cliente: " + e.getMessage());
                return;
            }

            int numeroPersonas = Integer.parseInt(TxtNumeroDePersonas.getText().trim());
            if (numeroPersonas <= 0) {
                JOptionPane.showMessageDialog(this, "Número de personas inválido.");
                return;
            }

            String estado = (String) CbxEstado.getSelectedItem();
            ArrayList<Integer> habitacionesSeleccionadas = obtenerHabitacionesSeleccionadas();

            if (habitacionesSeleccionadas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecciona al menos una habitación.");
                return;
            }

            if (!ValidacionConfirmado(fechaInicio, estado)) {
                JOptionPane.showMessageDialog(this, "Solo puedes cambiar el estado a 'confirmada' el mismo día de inicio de la reservación.");
                return;
            }

            int capacidadTotal = obtenerCapacidadTotal(habitacionesSeleccionadas);
            if (numeroPersonas > capacidadTotal) {
                JOptionPane.showMessageDialog(this, "La capacidad total (" + capacidadTotal + ") no es suficiente para " + numeroPersonas + " personas.");
                return;
            }

            int noches = calcularNoches(fechaInicio, fechaFin);
            double total = calcularTotal(habitacionesSeleccionadas, noches);

            try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
                if (modo.equals("agregar")) {
                    String sql = "INSERT INTO reservaciones (id_cliente, fecha_inicio, fecha_fin, numero_personas, fecha_reservacion, estado, total) VALUES (?, ?, ?, ?, NOW(), ?, ?)";
                    PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    ps.setInt(1, idCliente);
                    ps.setTimestamp(2, fechaInicio);
                    ps.setTimestamp(3, fechaFin);
                    ps.setInt(4, numeroPersonas);
                    ps.setString(5, estado);
                    ps.setDouble(6, total);
                    ps.executeUpdate();

                    ResultSet rs = ps.getGeneratedKeys();
                    int idReservacion = rs.next() ? rs.getInt(1) : -1;
                    guardarDetalleHabitaciones(con, idReservacion, habitacionesSeleccionadas);
                    registrarEstadoHabitaciones(con, idReservacion, fechaInicio, fechaFin);

                    JOptionPane.showMessageDialog(this, "Reservación agregada correctamente.");
                } else {
                    String sql = "UPDATE reservaciones SET fecha_inicio = ?, fecha_fin = ?, numero_personas = ?, estado = ?, total = ? WHERE id_reservacion = ?";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setTimestamp(1, fechaInicio);
                    ps.setTimestamp(2, fechaFin);
                    ps.setInt(3, numeroPersonas);
                    ps.setString(4, estado);
                    ps.setDouble(5, total);
                    ps.setInt(6, reservacion.getIdReservacion());
                    ps.executeUpdate();

                    guardarDetalleHabitaciones(con, reservacion.getIdReservacion(), habitacionesSeleccionadas);

                    JOptionPane.showMessageDialog(this, "Reservación actualizada correctamente.");
                }
                this.dispose();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
        }
    }

    private ArrayList<Integer> obtenerHabitacionesSeleccionadas() {
        ArrayList<Integer> lista = new ArrayList<>();
        DefaultTableModel modelo = (DefaultTableModel) JTableHabitaciones.getModel();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if ((boolean) modelo.getValueAt(i, 0)) {
                lista.add((int) modelo.getValueAt(i, 1));
            }
        }
        return lista;
    }

    private int calcularNoches(Timestamp fechaInicio, Timestamp fechaFin) {
        long diffMillis = fechaFin.getTime() - fechaInicio.getTime();
        return (int) Math.ceil(diffMillis / (1000 * 60 * 60 * 24.0));
    }

    private double calcularTotal(ArrayList<Integer> habitacionesSeleccionadas, int noches) {
        double total = 0;
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT SUM(t.precio_base) AS totalPrecio FROM habitaciones h JOIN tipohabitacion t ON h.id_tipo_habitacion = t.id_tipo_habitacion WHERE h.id_habitacion IN ("
                    + String.join(",", Collections.nCopies(habitacionesSeleccionadas.size(), "?")) + ")";
            PreparedStatement ps = con.prepareStatement(sql);
            for (int i = 0; i < habitacionesSeleccionadas.size(); i++) {
                ps.setInt(i + 1, habitacionesSeleccionadas.get(i));
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getDouble("totalPrecio") * noches;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al calcular total: " + e.getMessage());
        }
        return total;
    }

    private int obtenerCapacidadTotal(ArrayList<Integer> habitaciones) {
        int capacidad = 0;
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT SUM(t.capacidad_maxima) AS capacidadTotal FROM habitaciones h JOIN tipohabitacion t ON h.id_tipo_habitacion = t.id_tipo_habitacion WHERE h.id_habitacion IN ("
                    + String.join(",", Collections.nCopies(habitaciones.size(), "?")) + ")";
            PreparedStatement ps = con.prepareStatement(sql);
            for (int i = 0; i < habitaciones.size(); i++) {
                ps.setInt(i + 1, habitaciones.get(i));
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                capacidad = rs.getInt("capacidadTotal");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al calcular capacidad: " + e.getMessage());
        }
        return capacidad;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        BtnCancelar = new javax.swing.JButton();
        BtnGuardar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        LblTitulo = new javax.swing.JLabel();
        JChooserFechaInicio = new com.toedter.calendar.JDateChooser();
        JChooserFechaFin = new com.toedter.calendar.JDateChooser();
        TxtNumeroDePersonas = new javax.swing.JTextField();
        BtnVerHabitaciones = new javax.swing.JButton();
        LblFechaInicio = new javax.swing.JLabel();
        LblFechaFinalizacion = new javax.swing.JLabel();
        LblPersonas = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        JTableHabitaciones = new javax.swing.JTable();
        LblUsuario = new javax.swing.JLabel();
        CbxEstado = new javax.swing.JComboBox<>();
        LblEstado = new javax.swing.JLabel();
        TxtUsuario = new javax.swing.JTextField();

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

        jPanel1.setBackground(new java.awt.Color(255, 251, 246));
        jPanel1.setForeground(new java.awt.Color(253, 178, 65));

        LblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        LblTitulo.setText("Editar reservacion");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblTitulo)
                .addContainerGap(670, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LblTitulo)
                .addGap(33, 33, 33))
        );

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

        LblUsuario.setText("Usuario");

        CbxEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        LblEstado.setText("Estado");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(BtnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
            .addGroup(layout.createSequentialGroup()
                .addGap(71, 71, 71)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 591, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(TxtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(65, 65, 65)
                                .addComponent(CbxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 63, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(LblFechaInicio)
                                    .addComponent(JChooserFechaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(LblFechaFinalizacion)
                                    .addComponent(JChooserFechaFin, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(81, 81, 81)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(LblPersonas)
                                .addGap(216, 216, 216))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(TxtNumeroDePersonas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 94, Short.MAX_VALUE)
                                .addComponent(BtnVerHabitaciones)
                                .addGap(41, 41, 41))))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblUsuario)
                        .addGap(193, 193, 193)
                        .addComponent(LblEstado)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblUsuario)
                    .addComponent(LblEstado))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(CbxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TxtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblFechaInicio)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(JChooserFechaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblPersonas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnVerHabitaciones)
                            .addComponent(TxtNumeroDePersonas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LblFechaFinalizacion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(JChooserFechaFin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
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
        guardarReservacion();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnGuardarMouseClicked

    private void BtnCancelarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnCancelarMouseClicked
        this.dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCancelarMouseClicked

    private void TxtNumeroDePersonasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNumeroDePersonasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNumeroDePersonasActionPerformed

    private void BtnVerHabitacionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnVerHabitacionesMouseClicked
        buscarHabitaciones();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnVerHabitacionesMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnCancelar;
    private javax.swing.JButton BtnGuardar;
    private javax.swing.JButton BtnVerHabitaciones;
    private javax.swing.JComboBox<String> CbxEstado;
    private com.toedter.calendar.JDateChooser JChooserFechaFin;
    private com.toedter.calendar.JDateChooser JChooserFechaInicio;
    private javax.swing.JTable JTableHabitaciones;
    private javax.swing.JLabel LblEstado;
    private javax.swing.JLabel LblFechaFinalizacion;
    private javax.swing.JLabel LblFechaInicio;
    private javax.swing.JLabel LblPersonas;
    private javax.swing.JLabel LblTitulo;
    private javax.swing.JLabel LblUsuario;
    private javax.swing.JTextField TxtNumeroDePersonas;
    private javax.swing.JTextField TxtUsuario;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
