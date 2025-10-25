package views;

import java.sql.*;
import conexion.*;
import java.awt.*;
import javax.swing.JLabel;
import javax.swing.*;
import models.*;

public class Admin extends javax.swing.JFrame {

    private String tablaActual = "tipousuario";

    private int obtenerIdTipoHabitacion(String nombreTipoHabitacion) {
        int idTipo = -1;
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_tipo_habitacion FROM tipohabitacion WHERE nombre_tipo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, nombreTipoHabitacion);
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

    private int obtenerTipoDeUsuario(Connection conexion, String tipoNombre) throws SQLException {
        String query = "SELECT id_tipo_usuario FROM tipousuario WHERE nombre_tipo = ?";
        try (PreparedStatement ps = conexion.prepareStatement(query)) {
            ps.setString(1, tipoNombre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_tipo_usuario");
            } else {
                throw new SQLException("Tipo de usuario no encontrado: " + tipoNombre);
            }
        }
    }

    public int obtenerIdHabitacion(String numeroHabitacion) {
        int idHabitacion = -1;
        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sql = "SELECT id_habitacion FROM habitaciones WHERE numero_habitacion = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, numeroHabitacion);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idHabitacion = rs.getInt("id_habitacion");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener ID de habitación: " + e.getMessage());
        }
        return idHabitacion;
    }

    private void cargarDatosTabla(String nombreTabla) {
        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            Statement stmt = con.createStatement();
            ResultSet rs;

            switch (nombreTabla) {
                case "usuarios":
                    rs = stmt.executeQuery(
                            "SELECT u.id_usuario, c.nombre, u.correo, u.contrasena, t.nombre_tipo, u.estado_cuenta "
                            + "FROM usuarios u "
                            + "JOIN tipousuario t ON u.id_tipo_usuario = t.id_tipo_usuario "
                            + "LEFT JOIN clientes c ON u.id_usuario = c.id_usuario"
                    );
                    break;

                case "reservaciones":
                    rs = stmt.executeQuery(
                            "SELECT r.id_reservacion, c.nombre AS cliente, r.fecha_inicio, r.fecha_fin, "
                            + "r.numero_personas, r.fecha_reservacion, r.total, r.estado "
                            + "FROM reservaciones r "
                            + "JOIN clientes c ON r.id_cliente = c.id_cliente"
                    );
                    break;

                case "detallereservacion":
                    rs = stmt.executeQuery(
                            "SELECT dr.id_reservacion, c.nombre AS cliente, h.numero_habitacion, "
                            + "th.nombre_tipo AS tipo_habitacion "
                            + "FROM detallereservacion dr "
                            + "JOIN reservaciones r ON dr.id_reservacion = r.id_reservacion "
                            + "JOIN clientes c ON r.id_cliente = c.id_cliente "
                            + "JOIN habitaciones h ON dr.id_habitacion = h.id_habitacion "
                            + "JOIN tipohabitacion th ON h.id_tipo_habitacion = th.id_tipo_habitacion"
                    );
                    break;

                case "habitaciones":
                    rs = stmt.executeQuery(
                            "SELECT h.id_habitacion, h.numero_habitacion, th.nombre_tipo AS tipo_habitacion "
                            + "FROM habitaciones h "
                            + "JOIN tipohabitacion th ON h.id_tipo_habitacion = th.id_tipo_habitacion"
                    );
                    break;

                case "estadohabitacion":
                    rs = stmt.executeQuery(
                            "SELECT eh.id_estado, h.numero_habitacion, th.nombre_tipo AS tipo_habitacion, "
                            + "eh.fecha, eh.estado "
                            + "FROM estadohabitacion eh "
                            + "JOIN habitaciones h ON eh.id_habitacion = h.id_habitacion "
                            + "JOIN tipohabitacion th ON h.id_tipo_habitacion = th.id_tipo_habitacion "
                            + "WHERE eh.fecha >= CURDATE()"
                    );
                    break;
                case "clientes":
                    rs = stmt.executeQuery(
                            "SELECT c.id_cliente, c.nombre, u.correo, c.telefono, c.direccion, c.genero, c.fecha_nacimiento "
                            + "FROM clientes c "
                            + "LEFT JOIN usuarios u ON c.id_usuario = u.id_usuario"
                    );
                    break;

                default:
                    rs = stmt.executeQuery("SELECT * FROM " + nombreTabla);
                    break;
            }

            ResultSetMetaData metaData = rs.getMetaData();
            int columnas = metaData.getColumnCount();
            String[] nombresColumnas = new String[columnas];
            for (int i = 0; i < columnas; i++) {
                nombresColumnas[i] = metaData.getColumnName(i + 1);
            }

            javax.swing.table.DefaultTableModel modelo = new javax.swing.table.DefaultTableModel(nombresColumnas, 0);
            while (rs.next()) {
                Object[] fila = new Object[columnas];
                for (int i = 0; i < columnas; i++) {
                    fila[i] = rs.getObject(i + 1);
                }
                modelo.addRow(fila);
            }
            JTblTabla.setModel(modelo);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar datos de " + nombreTabla + ": " + e.getMessage());
        }
        if (nombreTabla.equals("usuarios") || nombreTabla.equals("estadohabitacion")) {
            BtnBorrar.setVisible(true);
        } else {
            BtnBorrar.setVisible(false);
        }
        if (nombreTabla.equals("detallereservacion")) {
            BtnAgregar.setVisible(false);
            BtnEditar.setVisible(false);
        }else{
            BtnAgregar.setVisible(true);
            BtnEditar.setVisible(true);
        }
    }

    private void Estilo() {
        Font roboto = new Font("Roboto", Font.PLAIN, 14);
        Color fondoSuave = new Color(255, 250, 240);
        Color textoElegante = new Color(102, 51, 0);
        Color doradoClaro = new Color(255, 248, 220);
        Color bordeDorado = new Color(255, 195, 41);
        Color naranjaFuerte = new Color(255, 140, 0);

        getContentPane().setBackground(fondoSuave);
        PanelMenu.setBackground(Color.WHITE);

        JLabel[] labelsMenu = {
            LblTipoUsuario, LblUsuarios, LblTipoHabitacion, LblHabitaciones,
            LblEstadoHabitacion, LblReservaciones, LblDetalle, LblCliente,
            jLabel1, jLabel2
        };
        for (JLabel lbl : labelsMenu) {
            lbl.setFont(roboto);
            lbl.setForeground(textoElegante);
        }
        jLabel1.setFont(new Font("Roboto", Font.BOLD, 22));
        jLabel2.setFont(roboto);

        LblNombreTabla.setFont(new Font("Roboto", Font.BOLD, 20));
        LblNombreTabla.setForeground(textoElegante);
        LblSubtituloTabla.setFont(roboto);
        LblSubtituloTabla.setForeground(textoElegante);

        JButton[] botones = {BtnAgregar, BtnBorrar, BtnEditar};
        for (JButton boton : botones) {
            boton.setFont(roboto);
            boton.setBackground(naranjaFuerte);
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            boton.putClientProperty("JButton.buttonType", "roundRect");
        }

        JTblTabla.setFont(roboto);
        JTblTabla.setRowHeight(24);
        JTblTabla.setSelectionBackground(new Color(255, 230, 180));
        JTblTabla.setGridColor(bordeDorado);
        JTblTabla.getTableHeader().setFont(new Font("Roboto", Font.BOLD, 13));
        JTblTabla.getTableHeader().setBackground(new Color(255, 215, 130));
        JTblTabla.getTableHeader().setForeground(textoElegante);
    }

    private void actualizarEstiloSeleccionado(javax.swing.JLabel seleccionado) {
        LblTipoUsuario.setForeground(java.awt.Color.BLACK);
        LblUsuarios.setForeground(java.awt.Color.BLACK);
        LblTipoHabitacion.setForeground(java.awt.Color.BLACK);
        LblHabitaciones.setForeground(java.awt.Color.BLACK);
        LblReservaciones.setForeground(java.awt.Color.BLACK);
        LblEstadoHabitacion.setForeground(java.awt.Color.BLACK);
        LblDetalle.setForeground(java.awt.Color.BLACK);
        LblCliente.setForeground(java.awt.Color.BLACK);

        seleccionado.setForeground(new java.awt.Color(253, 178, 65));
    }

    public Admin() {

        initComponents();
        Estilo();
        cargarDatosTabla("tipousuario");
        actualizarEstiloSeleccionado(LblTipoUsuario);
        LblNombreTabla.setText("Tipo usuario");
        LblSubtituloTabla.setText("Manejo de tipos de usuario");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        PanelMenu = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        LblTipoUsuario = new javax.swing.JLabel();
        LblUsuarios = new javax.swing.JLabel();
        LblTipoHabitacion = new javax.swing.JLabel();
        LblHabitaciones = new javax.swing.JLabel();
        LblEstadoHabitacion = new javax.swing.JLabel();
        LblReservaciones = new javax.swing.JLabel();
        LblDetalle = new javax.swing.JLabel();
        LblCerrarSeison = new javax.swing.JLabel();
        LblCliente = new javax.swing.JLabel();
        LblSubtituloTabla = new javax.swing.JLabel();
        BtnAgregar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        JTblTabla = new javax.swing.JTable();
        BtnBorrar = new javax.swing.JButton();
        BtnEditar = new javax.swing.JButton();
        LblNombreTabla = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        PanelMenu.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setText("Hotel");

        jLabel2.setText("Administrador");

        LblTipoUsuario.setForeground(new java.awt.Color(253, 178, 65));
        LblTipoUsuario.setText("Tipo_usuario");
        LblTipoUsuario.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblTipoUsuarioMouseClicked(evt);
            }
        });

        LblUsuarios.setText("Usuarios");
        LblUsuarios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblUsuariosMouseClicked(evt);
            }
        });

        LblTipoHabitacion.setText("Tipo_habitacion");
        LblTipoHabitacion.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblTipoHabitacionMouseClicked(evt);
            }
        });

        LblHabitaciones.setText("Habitaciones");
        LblHabitaciones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblHabitacionesMouseClicked(evt);
            }
        });

        LblEstadoHabitacion.setText("Estado_habitacion");
        LblEstadoHabitacion.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblEstadoHabitacionMouseClicked(evt);
            }
        });

        LblReservaciones.setText("Reservaciones");
        LblReservaciones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblReservacionesMouseClicked(evt);
            }
        });

        LblDetalle.setText("Detalle");
        LblDetalle.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblDetalleMouseClicked(evt);
            }
        });

        LblCerrarSeison.setForeground(new java.awt.Color(255, 0, 0));
        LblCerrarSeison.setText("Cerrar sesion");
        LblCerrarSeison.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblCerrarSeisonMouseClicked(evt);
            }
        });

        LblCliente.setText("Clientes");
        LblCliente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LblClienteMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout PanelMenuLayout = new javax.swing.GroupLayout(PanelMenu);
        PanelMenu.setLayout(PanelMenuLayout);
        PanelMenuLayout.setHorizontalGroup(
            PanelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelMenuLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(PanelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblCliente)
                    .addComponent(LblCerrarSeison)
                    .addComponent(LblDetalle)
                    .addComponent(LblReservaciones)
                    .addComponent(LblEstadoHabitacion)
                    .addComponent(LblHabitaciones)
                    .addComponent(LblTipoHabitacion)
                    .addComponent(LblUsuarios)
                    .addComponent(LblTipoUsuario)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        PanelMenuLayout.setVerticalGroup(
            PanelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelMenuLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addComponent(LblTipoUsuario)
                .addGap(18, 18, 18)
                .addComponent(LblUsuarios)
                .addGap(18, 18, 18)
                .addComponent(LblTipoHabitacion)
                .addGap(18, 18, 18)
                .addComponent(LblHabitaciones)
                .addGap(18, 18, 18)
                .addComponent(LblReservaciones)
                .addGap(18, 18, 18)
                .addComponent(LblEstadoHabitacion)
                .addGap(18, 18, 18)
                .addComponent(LblDetalle)
                .addGap(31, 31, 31)
                .addComponent(LblCliente)
                .addGap(42, 42, 42)
                .addComponent(LblCerrarSeison)
                .addGap(24, 24, 24))
        );

        LblSubtituloTabla.setText("Manejo de tipos de usuario");

        BtnAgregar.setBackground(new java.awt.Color(253, 178, 65));
        BtnAgregar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        BtnAgregar.setText("Agregar nuevo");
        BtnAgregar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnAgregarMouseClicked(evt);
            }
        });

        JTblTabla.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(253, 178, 65)));
        JTblTabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"a", "b", "c"},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "id_Tipo", "nombre", "descripcion"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(JTblTabla);

        BtnBorrar.setText("Borrar");
        BtnBorrar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnBorrarMouseClicked(evt);
            }
        });
        BtnBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBorrarActionPerformed(evt);
            }
        });

        BtnEditar.setText("Editar");
        BtnEditar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnEditarMouseClicked(evt);
            }
        });

        LblNombreTabla.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        LblNombreTabla.setText("Tipo_usuario");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(PanelMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblNombreTabla)
                            .addComponent(LblSubtituloTabla))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 206, Short.MAX_VALUE)
                        .addComponent(BtnEditar)
                        .addGap(18, 18, 18)
                        .addComponent(BtnBorrar)
                        .addGap(18, 18, 18)
                        .addComponent(BtnAgregar)
                        .addGap(35, 35, 35))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 679, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelMenu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(LblNombreTabla)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(LblSubtituloTabla))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnAgregar)
                            .addComponent(BtnBorrar)
                            .addComponent(BtnEditar))))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBorrarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnBorrarActionPerformed

    private void LblTipoUsuarioMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblTipoUsuarioMouseClicked
        cargarDatosTabla("tipousuario");
        LblNombreTabla.setText("Tipo_usuario");
        LblSubtituloTabla.setText("Manejo de tipos de usuario");
        tablaActual = "tipousuario";
        actualizarEstiloSeleccionado(LblTipoUsuario);
        // TODO add your handling code here:
    }//GEN-LAST:event_LblTipoUsuarioMouseClicked

    private void LblUsuariosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblUsuariosMouseClicked
        cargarDatosTabla("usuarios");
        LblNombreTabla.setText("Usuarios");
        LblSubtituloTabla.setText("Manejo de usuarios");
        tablaActual = "usuarios";
        actualizarEstiloSeleccionado(LblUsuarios);
        // TODO add your handling code here:
    }//GEN-LAST:event_LblUsuariosMouseClicked

    private void LblTipoHabitacionMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblTipoHabitacionMouseClicked
        cargarDatosTabla("tipohabitacion");
        LblNombreTabla.setText("Tipo de habitaciones");
        LblSubtituloTabla.setText("Manejo de tipos de habitacion");
        tablaActual = "tipohabitacion";
        actualizarEstiloSeleccionado(LblTipoHabitacion);

        // TODO add your handling code here:
    }//GEN-LAST:event_LblTipoHabitacionMouseClicked

    private void LblHabitacionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblHabitacionesMouseClicked
        cargarDatosTabla("habitaciones");
        LblNombreTabla.setText("Habitaciones");
        LblSubtituloTabla.setText("Manejo de habitaciones");
        tablaActual = "habitaciones";
        actualizarEstiloSeleccionado(LblHabitaciones);
        // TODO add your handling code here:
    }//GEN-LAST:event_LblHabitacionesMouseClicked

    private void LblReservacionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblReservacionesMouseClicked
        cargarDatosTabla("reservaciones");
        LblNombreTabla.setText("Reservaciones");
        LblSubtituloTabla.setText("Manejo de reservaciones");
        tablaActual = "reservaciones";
        actualizarEstiloSeleccionado(LblReservaciones);
        // TODO add your handling code here:
    }//GEN-LAST:event_LblReservacionesMouseClicked

    private void LblEstadoHabitacionMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblEstadoHabitacionMouseClicked
        cargarDatosTabla("estadohabitacion");
        LblNombreTabla.setText("Estado de habitaciones");
        LblSubtituloTabla.setText("Manejo de estado de habitaciones");
        tablaActual = "estadohabitacion";
        actualizarEstiloSeleccionado(LblEstadoHabitacion);
        // TODO add your handling code here:
    }//GEN-LAST:event_LblEstadoHabitacionMouseClicked

    private void LblDetalleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblDetalleMouseClicked
        cargarDatosTabla("detallereservacion");
        LblNombreTabla.setText("Detalle de reservacion");
        LblSubtituloTabla.setText("Manejo de detalles");
        tablaActual = "detallereservacion";
        actualizarEstiloSeleccionado(LblDetalle);
        // TODO add your handling code here:
    }//GEN-LAST:event_LblDetalleMouseClicked

    private void BtnAgregarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnAgregarMouseClicked
        switch (tablaActual) {
            case "usuarios":
                AgregarUsuarioD agregarUsuarioD = new AgregarUsuarioD(this, true, null, "agregar");
                agregarUsuarioD.setLocationRelativeTo(this);
                agregarUsuarioD.setVisible(true);
                break;
            case "tipousuario":
                AgregarTipoUsuario agregarTipo = new AgregarTipoUsuario(this, true, null, "agregar");
                agregarTipo.setLocationRelativeTo(this);
                agregarTipo.setVisible(true);
                break;
            case "tipohabitacion":
                AgregarTipoHabitacion agregarHabitacion = new AgregarTipoHabitacion(this, true, null, "agregar");
                agregarHabitacion.setLocationRelativeTo(this);
                agregarHabitacion.setVisible(true);
                break;
            case "habitaciones":
                AgregarHabitacion agregarHab = new AgregarHabitacion(this, true, null, "agregar");
                agregarHab.setLocationRelativeTo(this);
                agregarHab.setVisible(true);
                break;
            case "detallereservacion":
                AgregarDetalles agregarDetalle = new AgregarDetalles(this, true, -1, -1, "agregar");
                agregarDetalle.setLocationRelativeTo(this);
                agregarDetalle.setVisible(true);
                break;
            case "reservaciones":
                AgregarReservacion agregarReservacion = new AgregarReservacion(this, true, null, "agregar");
                agregarReservacion.setLocationRelativeTo(this);
                agregarReservacion.setVisible(true);
                cargarDatosTabla("reservaciones");
                break;
            case "estadohabitacion":
                AgregarEstadoHabitacion agregarEstado = new AgregarEstadoHabitacion(this, true, null, "agregar");
                agregarEstado.setLocationRelativeTo(this);
                agregarEstado.setVisible(true);
                cargarDatosTabla("estadohabitacion");
                break;
            case "clientes":
                AgregarCliente agregarCliente = new AgregarCliente(this, true, -1, "agregar");
                agregarCliente.setLocationRelativeTo(this);
                agregarCliente.setVisible(true);
                cargarDatosTabla("clientes");
                break;
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAgregarMouseClicked

    private void BtnBorrarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnBorrarMouseClicked
        int fila = JTblTabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un registro para eliminar.");
            return;
        }

        int id = Integer.parseInt(JTblTabla.getValueAt(fila, 0).toString());

        if (tablaActual.equals("usuarios")) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Deseas desactivar (inhabilitar) este usuario?",
                    "Confirmar desactivación",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
                    String sql = "UPDATE usuarios SET estado_cuenta = 'inactiva' WHERE id_usuario = ?";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Usuario desactivado correctamente.");
                    cargarDatosTabla("usuarios");
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Error al desactivar usuario: " + e.getMessage());
                }
            }
        } else if (tablaActual.equals("estadohabitacion")) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Estás seguro que deseas eliminar este estado de habitación?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
                    String sql = "DELETE FROM estadohabitacion WHERE id_estado = ?";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Estado eliminado correctamente.");
                    cargarDatosTabla("estadohabitacion");
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Error al eliminar estado: " + e.getMessage());
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Eliminación no permitida para esta tabla.");
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnBorrarMouseClicked

    private void BtnEditarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnEditarMouseClicked
        int fila = JTblTabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(null, "Selecciona un registro para editar.");
            return;
        }

        try (Connection conexion = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            int id = Integer.parseInt(JTblTabla.getValueAt(fila, 0).toString());

            switch (tablaActual) {
                case "usuarios":
                    Object objNombre = JTblTabla.getValueAt(fila, 1);
                    String nombre = (objNombre != null) ? objNombre.toString() : "";
                    String correo = JTblTabla.getValueAt(fila, 2).toString();
                    String contrasena = JTblTabla.getValueAt(fila, 3).toString();
                    String tipoNombre = JTblTabla.getValueAt(fila, 4).toString();
                    String estado = JTblTabla.getValueAt(fila, 5).toString();

                    int idTipoUsuario = obtenerTipoDeUsuario(conexion, tipoNombre);

                    Usuario usuario = new Usuario(id, nombre, correo, contrasena, idTipoUsuario, estado);
                    AgregarUsuarioD dialogo = new AgregarUsuarioD(this, true, usuario, "editar");
                    dialogo.setLocationRelativeTo(this);
                    dialogo.setVisible(true);
                    break;
                case "tipousuario":
                    String nombreTipo = JTblTabla.getValueAt(fila, 1).toString();
                    String descripcion = JTblTabla.getValueAt(fila, 2).toString();
                    models.TipoUsuario tipoUsuario = new models.TipoUsuario(id, nombreTipo, descripcion);
                    AgregarTipoUsuario editarTipo = new AgregarTipoUsuario(this, true, tipoUsuario, "editar");
                    editarTipo.setLocationRelativeTo(this);
                    editarTipo.setVisible(true);
                    break;
                case "tipohabitacion":
                    String nombreHab = JTblTabla.getValueAt(fila, 1).toString();
                    int capacidad = Integer.parseInt(JTblTabla.getValueAt(fila, 2).toString());
                    double precio = Double.parseDouble(JTblTabla.getValueAt(fila, 3).toString());
                    String descHab = JTblTabla.getValueAt(fila, 4).toString();
                    TipoHabitacion tipoHabitacion = new TipoHabitacion(id, nombreHab, capacidad, precio, descHab);
                    AgregarTipoHabitacion editarHabitacion = new AgregarTipoHabitacion(this, true, tipoHabitacion, "editar");
                    editarHabitacion.setLocationRelativeTo(this);
                    editarHabitacion.setVisible(true);
                    break;
                case "habitaciones":
                    String numeroHabitacion = JTblTabla.getValueAt(fila, 1).toString();
                    String tipoHabitacionNombre = JTblTabla.getValueAt(fila, 2).toString();
                    int idTipoHab = obtenerIdTipoHabitacion(tipoHabitacionNombre);
                    Habitacion habitacion = new Habitacion(id, numeroHabitacion, idTipoHab);
                    AgregarHabitacion dialogoHabitacion = new AgregarHabitacion(this, true, habitacion, "editar");
                    dialogoHabitacion.setLocationRelativeTo(this);
                    dialogoHabitacion.setVisible(true);
                    break;
                case "detallereservacion":
                    try {
                        int idReservacion = Integer.parseInt(JTblTabla.getValueAt(fila, 0).toString());
                        String numeroHab = JTblTabla.getValueAt(fila, 2).toString();
                        int idHabitacion = obtenerIdHabitacion(numeroHab);

                        AgregarDetalles editarDetalle = new AgregarDetalles(this, true, idReservacion, idHabitacion, "editar");
                        editarDetalle.setLocationRelativeTo(this);
                        editarDetalle.setVisible(true);

                        cargarDatosTabla("detallereservacion");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Error al convertir IDs: " + ex.getMessage());
                    }
                    break;
                case "reservaciones":
                    try {
                        int idReservacion = Integer.parseInt(JTblTabla.getValueAt(fila, 0).toString());
                        AgregarReservacion editarReservacion = new AgregarReservacion(this, true, idReservacion, "editar");
                        editarReservacion.setLocationRelativeTo(this);
                        editarReservacion.setVisible(true);
                        cargarDatosTabla("reservaciones");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "ID de reservación inválido: " + ex.getMessage());
                    }
                    break;
                case "estadohabitacion":
                    try {
                        int idEstado = Integer.parseInt(JTblTabla.getValueAt(fila, 0).toString());
                        AgregarEstadoHabitacion editarEstado = new AgregarEstadoHabitacion(this, true, idEstado, "editar");
                        editarEstado.setLocationRelativeTo(this);
                        editarEstado.setVisible(true);
                        cargarDatosTabla("estadohabitacion");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "ID inválido: " + ex.getMessage());
                    }
                    break;
                case "clientes":
                    int idCliente = Integer.parseInt(JTblTabla.getValueAt(fila, 0).toString());
                    AgregarCliente editarCliente = new AgregarCliente(this, true, idCliente, "editar");
                    editarCliente.setLocationRelativeTo(this);
                    editarCliente.setVisible(true);
                    cargarDatosTabla("clientes");
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Edición no implementada para esta tabla.");
                    break;
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al conectar con la base de datos: " + e.getMessage());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error inesperado: " + ex.getMessage());
        }

        // TODO add your handling code here:
    }//GEN-LAST:event_BtnEditarMouseClicked

    private void LblCerrarSeisonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblCerrarSeisonMouseClicked

        int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres cerrar sesión?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            this.dispose();
            Login login = new Login();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_LblCerrarSeisonMouseClicked

    private void LblClienteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LblClienteMouseClicked
        cargarDatosTabla("clientes");
        LblNombreTabla.setText("Clientes");
        LblSubtituloTabla.setText("Manejo de clientes");
        tablaActual = "clientes";
        actualizarEstiloSeleccionado(LblCliente);
        // TODO add your handling code here:
    }//GEN-LAST:event_LblClienteMouseClicked

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnAgregar;
    private javax.swing.JButton BtnBorrar;
    private javax.swing.JButton BtnEditar;
    private javax.swing.JTable JTblTabla;
    private javax.swing.JLabel LblCerrarSeison;
    private javax.swing.JLabel LblCliente;
    private javax.swing.JLabel LblDetalle;
    private javax.swing.JLabel LblEstadoHabitacion;
    private javax.swing.JLabel LblHabitaciones;
    private javax.swing.JLabel LblNombreTabla;
    private javax.swing.JLabel LblReservaciones;
    private javax.swing.JLabel LblSubtituloTabla;
    private javax.swing.JLabel LblTipoHabitacion;
    private javax.swing.JLabel LblTipoUsuario;
    private javax.swing.JLabel LblUsuarios;
    private javax.swing.JPanel PanelMenu;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
