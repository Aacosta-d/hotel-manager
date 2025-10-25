package views;

import java.sql.*;
import java.util.Date;
import conexion.*;
import java.awt.CardLayout;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;

/**
 *
 * @author becke
 */
public class Recepcionista extends javax.swing.JFrame {

    /**
     * Creates new form Recepcionista
     */
    private CardLayout cardLayout;

    public Recepcionista() {
        initComponents();
        Estilo();
        cardLayout = new CardLayout();
        PanelContenido.setLayout(cardLayout);
        PanelContenido.add(PanelDisponibilidad, "disponibilidad");
        PanelContenido.add(PanelClientes, "clientes");
        cardLayout.show(PanelContenido, "disponibilidad");
        this.pack();
        this.setLocationRelativeTo(null);
        PanelCliente.setVisible(false);
        BtnAñadir.setVisible(false);
        BtnReservaciones.setVisible(false);
        limpiarCamposCliente();
    }

    private void limpiarCamposCliente() {
        TxtNombreCliente.setText("");
        TxtTelefono.setText("");
        TxtDireccion.setText("");
        DateChooserFechaNac.setDate(null);
        CbxSexo.setSelectedIndex(0);
        BtnAñadir.setText("Añadir");
        BtnReservaciones.setVisible(false);
        BtnAñadir.setVisible(false);
        PanelCliente.setVisible(false);
        this.pack();
    }

    private void Estilo() {
        Font roboto = new Font("Roboto", Font.PLAIN, 14);
        Color doradoClaro = new Color(255, 248, 220);
        Color bordeDorado = new Color(255, 195, 41);
        Color naranjaFuerte = new Color(255, 140, 0);
        Color fondoSuave = new Color(255, 250, 240);
        Color textoElegante = new Color(102, 51, 0);

        getContentPane().setBackground(fondoSuave);
        PanelClientes.setBackground(fondoSuave);
        PanelDisponibilidad.setBackground(fondoSuave);
        PanelSuperior.setBackground(new Color(255, 195, 41));

        PanelCliente.setBackground(Color.WHITE);
        PanelCliente.setBorder(BorderFactory.createLineBorder(bordeDorado, 1));

        LblCliente.setFont(roboto);
        LblCliente.setForeground(textoElegante);
        LblDireccion.setFont(roboto);
        LblDireccion.setForeground(textoElegante);
        LblTelefono.setFont(roboto);
        LblTelefono.setForeground(textoElegante);
        LblFechaNac.setFont(roboto);
        LblFechaNac.setForeground(textoElegante);
        LblGenero.setFont(roboto);
        LblGenero.setForeground(textoElegante);
        LblRcepcionista.setFont(new Font("Roboto", Font.BOLD, 18));
        LblRcepcionista.setForeground(Color.WHITE);
        jLabel1.setFont(roboto);
        jLabel1.setForeground(textoElegante);
        jLabel2.setFont(roboto);
        jLabel2.setForeground(textoElegante);

        JTextField[] campos = {TxtCliente, TxtNombreCliente, TxtTelefono, TxtDireccion};
        for (JTextField campo : campos) {
            campo.setFont(roboto);
            campo.setBackground(Color.WHITE);
            campo.setForeground(textoElegante);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bordeDorado),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        }

        CbxSexo.setFont(roboto);
        CbxSexo.setBackground(Color.WHITE);
        CbxSexo.setForeground(textoElegante);
        CbxSexo.setBorder(BorderFactory.createLineBorder(bordeDorado));

        DateChooserFechaNac.setFont(roboto);
        DateChooserFechaNac.setBackground(Color.WHITE);
        DateChooserFechaNac.setForeground(textoElegante);
        DateChooserFechaNac.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bordeDorado),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JButton[] botones = {BtnAñadir, BtnBuscar, BtnReservaciones, BtnVolver1, BtnVolver2, BtnAñadirClientes};
        for (JButton boton : botones) {
            boton.setFont(new Font("Roboto", Font.PLAIN, 14));
            boton.setBackground(new Color(219, 101, 0));
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            boton.putClientProperty("JButton.buttonType", "roundRect");

            boton.setMargin(new Insets(10, 20, 10, 20));
        }

        jTable1.setFont(roboto);
        jTable1.setRowHeight(25);
        jTable1.setSelectionBackground(new Color(255, 230, 180));
        jTable1.setGridColor(bordeDorado);
    }

    private void cargarDisponibilidadPorFecha(java.sql.Date fecha) {
        DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
        modelo.setRowCount(0);

        String sql = """
        SELECT h.numero_habitacion, t.nombre_tipo, t.capacidad_maxima,
               COALESCE(e.estado, 'disponible') AS estado
        FROM habitaciones h
        JOIN tipohabitacion t ON h.id_tipo_habitacion = t.id_tipo_habitacion
        LEFT JOIN estadohabitacion e ON h.id_habitacion = e.id_habitacion AND e.fecha = ?
        ORDER BY h.numero_habitacion
    """;

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, fecha);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getString("numero_habitacion"),
                    rs.getString("nombre_tipo"),
                    rs.getInt("capacidad_maxima"),
                    rs.getString("estado")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar disponibilidad.");
        }
    }

    private boolean clienteExiste(String nombre) {
        String query = "SELECT COUNT(*) FROM clientes WHERE nombre = ?";

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass); PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al buscar cliente.");
        }
        return false;
    }

    private boolean cargarCliente(String nombre) {
        String query = "SELECT telefono, direccion, fecha_nacimiento, genero \n"
                + "FROM clientes \n"
                + "WHERE nombre = ?";

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass); PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                TxtTelefono.setText(rs.getString("telefono"));
                TxtDireccion.setText(rs.getString("direccion"));
                String genero = rs.getString("genero");
                CbxSexo.setSelectedItem(genero);

                DateChooserFechaNac.setDate(rs.getDate("fecha_nacimiento"));

                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar información del cliente.");
        }

        return false;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        PanelSuperior = new javax.swing.JPanel();
        LblRcepcionista = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        PanelContenido = new javax.swing.JPanel();
        PanelDisponibilidad = new javax.swing.JPanel();
        calendario1 = new com.toedter.calendar.JCalendar();
        BtnVolver1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        PanelClientes = new javax.swing.JPanel();
        BtnVolver2 = new javax.swing.JButton();
        TxtCliente = new javax.swing.JTextField();
        BtnBuscar = new javax.swing.JButton();
        PanelCliente = new javax.swing.JPanel();
        TxtTelefono = new javax.swing.JTextField();
        TxtDireccion = new javax.swing.JTextField();
        DateChooserFechaNac = new com.toedter.calendar.JDateChooser();
        CbxSexo = new javax.swing.JComboBox<>();
        LblTelefono = new javax.swing.JLabel();
        LblGenero = new javax.swing.JLabel();
        LblDireccion = new javax.swing.JLabel();
        LblFechaNac = new javax.swing.JLabel();
        LblCliente = new javax.swing.JLabel();
        BtnAñadir = new javax.swing.JButton();
        BtnReservaciones = new javax.swing.JButton();
        TxtNombreCliente = new javax.swing.JTextField();
        BtnAñadirClientes = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        LblRcepcionista.setText("Recepcionista");

        jLabel1.setText("Disponibilidad");
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });

        jLabel2.setText("Clientes");
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout PanelSuperiorLayout = new javax.swing.GroupLayout(PanelSuperior);
        PanelSuperior.setLayout(PanelSuperiorLayout);
        PanelSuperiorLayout.setHorizontalGroup(
            PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelSuperiorLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1)
                    .addComponent(LblRcepcionista))
                .addGap(65, 65, 65)
                .addComponent(jLabel2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        PanelSuperiorLayout.setVerticalGroup(
            PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelSuperiorLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(LblRcepcionista)
                .addGap(18, 18, 18)
                .addGroup(PanelSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        calendario1.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                calendario1PropertyChange(evt);
            }
        });

        BtnVolver1.setText("Cerrar sesion");
        BtnVolver1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnVolver1MouseClicked(evt);
            }
        });

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Habitacion", "Tipo", "Capacidad", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout PanelDisponibilidadLayout = new javax.swing.GroupLayout(PanelDisponibilidad);
        PanelDisponibilidad.setLayout(PanelDisponibilidadLayout);
        PanelDisponibilidadLayout.setHorizontalGroup(
            PanelDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelDisponibilidadLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(PanelDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelDisponibilidadLayout.createSequentialGroup()
                        .addComponent(BtnVolver1)
                        .addContainerGap(677, Short.MAX_VALUE))
                    .addGroup(PanelDisponibilidadLayout.createSequentialGroup()
                        .addComponent(calendario1, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(23, 23, 23))))
        );
        PanelDisponibilidadLayout.setVerticalGroup(
            PanelDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelDisponibilidadLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(PanelDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(calendario1, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(139, 139, 139)
                .addComponent(BtnVolver1)
                .addGap(16, 16, 16))
        );

        BtnVolver2.setText("Cerrar sesion");
        BtnVolver2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnVolver2MouseClicked(evt);
            }
        });
        BtnVolver2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnVolver2ActionPerformed(evt);
            }
        });

        BtnBuscar.setText("Buscar");
        BtnBuscar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnBuscarMouseClicked(evt);
            }
        });
        BtnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBuscarActionPerformed(evt);
            }
        });

        CbxSexo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Masculino", "Femenino", "Otro" }));

        LblTelefono.setText("Telefono");

        LblGenero.setText("Genero");

        LblDireccion.setText("Direccion");

        LblFechaNac.setText("Fecha de nacimiento");

        LblCliente.setText("Cliente");

        BtnAñadir.setText("Añadir");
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

        BtnReservaciones.setText("Reservaciones");
        BtnReservaciones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnReservacionesMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout PanelClienteLayout = new javax.swing.GroupLayout(PanelCliente);
        PanelCliente.setLayout(PanelClienteLayout);
        PanelClienteLayout.setHorizontalGroup(
            PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelClienteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, PanelClienteLayout.createSequentialGroup()
                        .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(PanelClienteLayout.createSequentialGroup()
                                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(LblTelefono)
                                    .addComponent(LblDireccion))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(PanelClienteLayout.createSequentialGroup()
                                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(TxtTelefono, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(TxtDireccion))
                                .addGap(168, 168, 168)))
                        .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(CbxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LblGenero)
                            .addComponent(LblFechaNac)
                            .addComponent(DateChooserFechaNac, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, PanelClienteLayout.createSequentialGroup()
                        .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LblCliente)
                            .addComponent(TxtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 305, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(PanelClienteLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(BtnReservaciones)
                        .addGap(61, 61, 61)
                        .addComponent(BtnAñadir)))
                .addGap(139, 139, 139))
        );
        PanelClienteLayout.setVerticalGroup(
            PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelClienteLayout.createSequentialGroup()
                .addComponent(LblCliente)
                .addGap(18, 18, 18)
                .addComponent(TxtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 35, Short.MAX_VALUE)
                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblTelefono)
                    .addComponent(LblGenero))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TxtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(CbxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblDireccion)
                    .addComponent(LblFechaNac))
                .addGap(9, 9, 9)
                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(TxtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(DateChooserFechaNac, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(PanelClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnAñadir)
                    .addComponent(BtnReservaciones))
                .addGap(15, 15, 15))
        );

        BtnAñadirClientes.setText("Añadir clientes");
        BtnAñadirClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtnAñadirClientesMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout PanelClientesLayout = new javax.swing.GroupLayout(PanelClientes);
        PanelClientes.setLayout(PanelClientesLayout);
        PanelClientesLayout.setHorizontalGroup(
            PanelClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelClientesLayout.createSequentialGroup()
                .addGroup(PanelClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelClientesLayout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addGroup(PanelClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(BtnAñadirClientes)
                            .addGroup(PanelClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(PanelCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelClientesLayout.createSequentialGroup()
                                    .addComponent(TxtCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 547, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(BtnBuscar)))))
                    .addGroup(PanelClientesLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(BtnVolver2)))
                .addContainerGap(77, Short.MAX_VALUE))
        );
        PanelClientesLayout.setVerticalGroup(
            PanelClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelClientesLayout.createSequentialGroup()
                .addComponent(BtnAñadirClientes)
                .addGap(17, 17, 17)
                .addGroup(PanelClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TxtCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnBuscar))
                .addGap(18, 18, 18)
                .addComponent(PanelCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addComponent(BtnVolver2)
                .addContainerGap())
        );

        javax.swing.GroupLayout PanelContenidoLayout = new javax.swing.GroupLayout(PanelContenido);
        PanelContenido.setLayout(PanelContenidoLayout);
        PanelContenidoLayout.setHorizontalGroup(
            PanelContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelDisponibilidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(PanelClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        PanelContenidoLayout.setVerticalGroup(
            PanelContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelContenidoLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(PanelDisponibilidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(PanelClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelSuperior, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(PanelContenido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(PanelSuperior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(PanelContenido, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void calendario1PropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_calendario1PropertyChange
        if ("calendar".equals(evt.getPropertyName())) {
            Date fechaSeleccionada = calendario1.getDate();
            if (fechaSeleccionada != null) {
                cargarDisponibilidadPorFecha(new java.sql.Date(fechaSeleccionada.getTime()));
            }
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_calendario1PropertyChange

    private void BtnVolver1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnVolver1MouseClicked
        int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres cerrar sesión?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            this.dispose();
            Login login = new Login();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnVolver1MouseClicked

    private void BtnVolver2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnVolver2MouseClicked
        int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres cerrar sesión?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            this.dispose();
            Login login = new Login();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnVolver2MouseClicked

    private void BtnAñadirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAñadirActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAñadirActionPerformed

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        cardLayout.show(PanelContenido, "disponibilidad");;
        // TODO add your handling code here:
    }//GEN-LAST:event_jLabel1MouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        cardLayout.show(PanelContenido, "clientes");
        // TODO add your handling code here:
    }//GEN-LAST:event_jLabel2MouseClicked

    private void BtnBuscarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnBuscarMouseClicked
        String nombre = TxtCliente.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un nombre para buscar.");
            return;
        }

        try (Connection con = Conexion.obtenerConexion(Sesion.dbUser, Sesion.dbPass)) {
            String sqlBuscarCliente = """
            SELECT id_cliente FROM clientes WHERE nombre = ?
        """;
            PreparedStatement psBuscar = con.prepareStatement(sqlBuscarCliente);
            psBuscar.setString(1, nombre);
            ResultSet rsBuscar = psBuscar.executeQuery();

            if (!rsBuscar.next()) {
                limpiarCamposCliente();
                TxtNombreCliente.setText(nombre);
                JOptionPane.showMessageDialog(this, "El cliente no existe. Puedes añadirlo.");
                return;
            }

            int idCliente = rsBuscar.getInt("id_cliente");

            String sqlCheckReservas = """
    SELECT COUNT(*) FROM reservaciones
    WHERE id_cliente = ? 
    AND CURDATE() BETWEEN DATE(fecha_inicio) AND DATE(fecha_fin)
    AND estado = 'confirmada'
""";
            PreparedStatement psCheck = con.prepareStatement(sqlCheckReservas);
            psCheck.setInt(1, idCliente);
            ResultSet rsCheck = psCheck.executeQuery();
            boolean tieneReservaHoy = false;

            if (rsCheck.next() && rsCheck.getInt(1) > 0) {
                tieneReservaHoy = true;
            }

            String sqlDatos = """
    SELECT telefono, direccion, genero, fecha_nacimiento, nombre
    FROM clientes
    WHERE id_cliente = ?
""";
            PreparedStatement psDatos = con.prepareStatement(sqlDatos);
            psDatos.setInt(1, idCliente);
            ResultSet rsDatos = psDatos.executeQuery();

            if (rsDatos.next()) {
                TxtNombreCliente.setText(rsDatos.getString("nombre"));
                TxtTelefono.setText(rsDatos.getString("telefono"));
                TxtDireccion.setText(rsDatos.getString("direccion"));
                String genero = rsDatos.getString("genero");
                if (genero != null) {
                    genero = genero.trim().toLowerCase();
                    for (int i = 0; i < CbxSexo.getItemCount(); i++) {
                        String item = CbxSexo.getItemAt(i).toLowerCase();
                        if (item.equals(genero)) {
                            CbxSexo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
                DateChooserFechaNac.setDate(rsDatos.getDate("fecha_nacimiento"));

                BtnReservaciones.setVisible(true);
                BtnAñadir.setText("Actualizar");

                if (!tieneReservaHoy) {
                    JOptionPane.showMessageDialog(this, "El cliente no tiene reservaciones activas para hoy.");
                } else {
                    JOptionPane.showMessageDialog(this, "Cliente encontrado con reservación activa.");
                }
            }

            BtnAñadir.setVisible(true);
            BtnAñadir.setText("Actualizar");
            PanelCliente.setVisible(true);
            this.pack();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al buscar cliente.");
        }

        // TODO add your handling code here:
    }//GEN-LAST:event_BtnBuscarMouseClicked

    private void BtnAñadirMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnAñadirMouseClicked
        String nombreCliente = TxtNombreCliente.getText().trim();
        String telefono = TxtTelefono.getText().trim();
        String direccion = TxtDireccion.getText().trim();
        String sexo = CbxSexo.getSelectedItem().toString();
        java.util.Date fechaNacUtil = DateChooserFechaNac.getDate();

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

            String sqlBuscarCliente = "SELECT id_cliente FROM clientes WHERE nombre = ?";
            PreparedStatement psBuscar = con.prepareStatement(sqlBuscarCliente);
            psBuscar.setString(1, nombreCliente);
            ResultSet rsBuscar = psBuscar.executeQuery();

            if (rsBuscar.next()) {

                int idCliente = rsBuscar.getInt("id_cliente");

                String sqlUpdate = """
        UPDATE clientes 
        SET telefono = ?, direccion = ?, genero = ?, fecha_nacimiento = ? 
        WHERE id_cliente = ?
    """;
                PreparedStatement psUpdate = con.prepareStatement(sqlUpdate);
                psUpdate.setString(1, telefono);
                psUpdate.setString(2, direccion);
                psUpdate.setString(3, sexo);
                psUpdate.setDate(4, fechaNacSql);
                psUpdate.setInt(5, idCliente);
                psUpdate.executeUpdate();

                JOptionPane.showMessageDialog(this, "Cliente actualizado con éxito.");
            } else {

                String sqlInsert = """
                INSERT INTO clientes (id_usuario, nombre, telefono, direccion, genero, fecha_nacimiento)
                VALUES (?, ?, ?, ?, ?, ?)
            """;
                PreparedStatement psInsert = con.prepareStatement(sqlInsert);
                psInsert.setNull(1, java.sql.Types.INTEGER);
                psInsert.setString(2, nombreCliente);
                psInsert.setString(3, telefono);
                psInsert.setString(4, direccion);
                psInsert.setString(5, sexo);
                psInsert.setDate(6, fechaNacSql);
                psInsert.executeUpdate();

                JOptionPane.showMessageDialog(this, "Cliente registrado con éxito.");
            }

            PanelCliente.setVisible(false);
            TxtCliente.setText("");
            TxtNombreCliente.setText("");

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar los datos del cliente.");
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAñadirMouseClicked

    private void BtnReservacionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnReservacionesMouseClicked
        String nombreCliente = TxtCliente.getText().trim();

        if (nombreCliente.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay cliente seleccionado.");
            return;
        }

        ConfirmacionRecepcion dialog = new ConfirmacionRecepcion(this, true);
        dialog.setNombreCliente(nombreCliente);
        dialog.cargarReservaciones(nombreCliente);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnReservacionesMouseClicked

    private void BtnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBuscarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnBuscarActionPerformed

    private void BtnAñadirClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtnAñadirClientesMouseClicked
        limpiarCamposCliente();
        BtnAñadir.setText("Añadir");
        BtnAñadir.setVisible(true);
        BtnReservaciones.setVisible(false);
        PanelCliente.setVisible(true);
        this.pack();
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnAñadirClientesMouseClicked

    private void BtnVolver2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnVolver2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnVolver2ActionPerformed

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnAñadir;
    private javax.swing.JButton BtnAñadirClientes;
    private javax.swing.JButton BtnBuscar;
    private javax.swing.JButton BtnReservaciones;
    private javax.swing.JButton BtnVolver1;
    private javax.swing.JButton BtnVolver2;
    private javax.swing.JComboBox<String> CbxSexo;
    private com.toedter.calendar.JDateChooser DateChooserFechaNac;
    private javax.swing.JLabel LblCliente;
    private javax.swing.JLabel LblDireccion;
    private javax.swing.JLabel LblFechaNac;
    private javax.swing.JLabel LblGenero;
    private javax.swing.JLabel LblRcepcionista;
    private javax.swing.JLabel LblTelefono;
    private javax.swing.JPanel PanelCliente;
    private javax.swing.JPanel PanelClientes;
    private javax.swing.JPanel PanelContenido;
    private javax.swing.JPanel PanelDisponibilidad;
    private javax.swing.JPanel PanelSuperior;
    private javax.swing.JTextField TxtCliente;
    private javax.swing.JTextField TxtDireccion;
    private javax.swing.JTextField TxtNombreCliente;
    private javax.swing.JTextField TxtTelefono;
    private com.toedter.calendar.JCalendar calendario1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
