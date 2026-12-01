/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases.gestion.gui;

/**
 *
 * @author Aldo
 */
import clases.Cliente;
import clases.DetallePedido;
import clases.Insumo;
import clases.PaquetePromocional;
import clases.Pedido;
import clases.Prenda;
import clases.ServicioAcabado;
import clases.Tela;
import clases.gestion.GestionPedidos;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 
 */
public class FrmPedidos extends javax.swing.JFrame {

    public static GestionPedidos gestion = new GestionPedidos();

    // Capacidad de la planta (prendas por dia)
    private static final int PRENDAS_POR_DIA = 100;

    // Detalle que se va armando antes de registrar
    private DetallePedido[] detalles = new DetallePedido[50];
    private int cantidadDetalles = 0;

    // Insumos requeridos
    private String[] codigosInsumos = new String[50];
    private int[] cantidadesInsumos = new int[50];
    private int cantidadInsumos = 0;

    // Servicios y paquetes elegidos
    private ServicioAcabado[] serviciosElegidos = new ServicioAcabado[10];
    private int cantidadServicios = 0;
    private PaquetePromocional[] paquetesElegidos = new PaquetePromocional[10];
    private int cantidadPaquetes = 0;

    // Componentes
    private JComboBox<String> cmbCliente = new JComboBox<>();
    private JTextField txtFechaEntrega = new JTextField(10);
    private JComboBox<String> cmbModelo = new JComboBox<>();
    private JTextField txtColor = new JTextField(8);
    private JComboBox<String> cmbTalla = new JComboBox<>(new String[]{"S", "M", "L", "XL"});
    private JTextField txtCantidad = new JTextField(5);
    private JComboBox<String> cmbInsumo = new JComboBox<>();
    private JTextField txtCantInsumo = new JTextField(5);
    private JComboBox<String> cmbServicio = new JComboBox<>();
    private JComboBox<String> cmbPaquete = new JComboBox<>();

    private JTable tblDetalle = new JTable(new DefaultTableModel(
            new Object[]{"Modelo", "Color", "Talla", "Cantidad"}, 0));
    private JTable tblInsumos = new JTable(new DefaultTableModel(
            new Object[]{"Insumo", "Cantidad"}, 0));
    private JTable tblExtras = new JTable(new DefaultTableModel(
            new Object[]{"Tipo", "Codigo", "Nombre"}, 0));
    private JTable tblStock = new JTable(new DefaultTableModel(
            new Object[]{"Tipo de tela", "Color", "Metros en stock"}, 0));
    private JTable tblPedidos = new JTable(new DefaultTableModel(
            new Object[]{"N°", "Cliente", "Fecha", "Entrega", "Prendas", "Estado"}, 0));

    public FrmPedidos() {
        setTitle("Registro de Pedidos de Produccion");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        armarVentana();
        cargarCombos();
        actualizarStock();
        actualizarPedidos();
        pack();
        setLocationRelativeTo(null);
    }

    private void armarVentana() {
        setLayout(new BorderLayout(5, 5));

        // ---- Arriba: datos del pedido ----
        JPanel pDatos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pDatos.add(new JLabel("Cliente:"));
        pDatos.add(cmbCliente);
        pDatos.add(new JLabel("Fecha de entrega (aaaa-mm-dd):"));
        pDatos.add(txtFechaEntrega);

        // ---- Centro: detalle, insumos, extras ----
        JPanel pCentro = new JPanel(new java.awt.GridLayout(3, 1, 5, 5));

        JPanel pDet = new JPanel(new BorderLayout());
        JPanel pDetTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pDetTop.add(new JLabel("Modelo:"));
        pDetTop.add(cmbModelo);
        pDetTop.add(new JLabel("Color:"));
        pDetTop.add(txtColor);
        pDetTop.add(new JLabel("Talla:"));
        pDetTop.add(cmbTalla);
        pDetTop.add(new JLabel("Cantidad:"));
        pDetTop.add(txtCantidad);
        JButton btnAgregarDetalle = new JButton("Agregar detalle");
        JButton btnQuitarDetalle = new JButton("Quitar ultimo");
        pDetTop.add(btnAgregarDetalle);
        pDetTop.add(btnQuitarDetalle);
        pDet.add(pDetTop, BorderLayout.NORTH);
        pDet.add(new JScrollPane(tblDetalle), BorderLayout.CENTER);

        JPanel pIns = new JPanel(new BorderLayout());
        JPanel pInsTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pInsTop.add(new JLabel("Insumo requerido:"));
        pInsTop.add(cmbInsumo);
        pInsTop.add(new JLabel("Cantidad:"));
        pInsTop.add(txtCantInsumo);
        JButton btnAgregarInsumo = new JButton("Agregar insumo");
        JButton btnQuitarInsumo = new JButton("Quitar ultimo");
        pInsTop.add(btnAgregarInsumo);
        pInsTop.add(btnQuitarInsumo);
        pIns.add(pInsTop, BorderLayout.NORTH);
        pIns.add(new JScrollPane(tblInsumos), BorderLayout.CENTER);

        JPanel pExt = new JPanel(new BorderLayout());
        JPanel pExtTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pExtTop.add(new JLabel("Servicio:"));
        pExtTop.add(cmbServicio);
        JButton btnAgregarServicio = new JButton("Agregar servicio");
        pExtTop.add(btnAgregarServicio);
        pExtTop.add(new JLabel("Paquete:"));
        pExtTop.add(cmbPaquete);
        JButton btnAgregarPaquete = new JButton("Agregar paquete");
        pExtTop.add(btnAgregarPaquete);
        JButton btnQuitarExtra = new JButton("Quitar ultimo");
        pExtTop.add(btnQuitarExtra);
        pExt.add(pExtTop, BorderLayout.NORTH);
        pExt.add(new JScrollPane(tblExtras), BorderLayout.CENTER);

        pCentro.add(pDet);
        pCentro.add(pIns);
        pCentro.add(pExt);

        // ---- Derecha: stock de telas (RF10) ----
        JPanel pStock = new JPanel(new BorderLayout());
        pStock.add(new JLabel("Stock de telas por tipo y color"), BorderLayout.NORTH);
        pStock.add(new JScrollPane(tblStock), BorderLayout.CENTER);
        JButton btnActualizarStock = new JButton("Actualizar stock");
        pStock.add(btnActualizarStock, BorderLayout.SOUTH);
        pStock.setPreferredSize(new java.awt.Dimension(300, 400));

        // ---- Abajo: registrar y lista de pedidos ----
        JPanel pAbajo = new JPanel(new BorderLayout());
        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRegistrar = new JButton("Registrar pedido");
        JButton btnLimpiar = new JButton("Limpiar");
        pBotones.add(btnRegistrar);
        pBotones.add(btnLimpiar);
        pAbajo.add(pBotones, BorderLayout.NORTH);
        JScrollPane spPedidos = new JScrollPane(tblPedidos);
        spPedidos.setPreferredSize(new java.awt.Dimension(800, 110));
        pAbajo.add(spPedidos, BorderLayout.CENTER);

        add(pDatos, BorderLayout.NORTH);
        add(pCentro, BorderLayout.CENTER);
        add(pStock, BorderLayout.EAST);
        add(pAbajo, BorderLayout.SOUTH);

        // ---- Eventos ----
        btnAgregarDetalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarDetalle();
            }
        });
        btnQuitarDetalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quitarDetalle();
            }
        });
        btnAgregarInsumo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarInsumo();
            }
        });
        btnQuitarInsumo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quitarInsumo();
            }
        });
        btnAgregarServicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarServicio();
            }
        });
        btnAgregarPaquete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarPaquete();
            }
        });
        btnQuitarExtra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quitarExtra();
            }
        });
        btnActualizarStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                actualizarStock();
            }
        });
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registrarPedido();
            }
        });
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                limpiarTodo();
            }
        });
    }

    // ================= CARGA DE DATOS =================

    private void cargarCombos() {
        cmbCliente.removeAllItems();
        Cliente[] clientes = FrmClientes.gestion.getClientes();
        for (int i = 0; i < FrmClientes.gestion.getCantidad(); i++) {
            cmbCliente.addItem(clientes[i].getDocumento() + " - " + clientes[i].getNombres());
        }

        cmbModelo.removeAllItems();
        Prenda[] prendas = FrmPrendas.gestion.getPrendas();
        for (int i = 0; i < FrmPrendas.gestion.getCantidad(); i++) {
            if (prendas[i].getEstado().equalsIgnoreCase("Activo")) {
                cmbModelo.addItem(prendas[i].getCodigo() + " - " + prendas[i].getNombre());
            }
        }

        cmbInsumo.removeAllItems();
        Insumo[] insumos = FrmInsumos.gestion.getInsumos();
        for (int i = 0; i < FrmInsumos.gestion.getCantidad(); i++) {
            cmbInsumo.addItem(insumos[i].getCodigo() + " - " + insumos[i].getNombre());
        }

        cmbServicio.removeAllItems();
        ServicioAcabado[] servicios = FrmServicios.gestion.getServicio();
        for (int i = 0; i < FrmServicios.gestion.getCantidad(); i++) {
            if (servicios[i].getEstado().equalsIgnoreCase("Activo")) {
                cmbServicio.addItem(servicios[i].getCodigo() + " - " + servicios[i].getNombre());
            }
        }

        cmbPaquete.removeAllItems();
        PaquetePromocional[] paquetes = FrmPaquetes.gestion.getPaquete();
        for (int i = 0; i < FrmPaquetes.gestion.getCantidad(); i++) {
            if (paquetes[i].getEstado().equalsIgnoreCase("Activo")) {
                cmbPaquete.addItem(paquetes[i].getCodigo() + " - " + paquetes[i].getNombre());
            }
        }
    }

    private void actualizarStock() {
        cargarCombos();
        DefaultTableModel modelo = (DefaultTableModel) tblStock.getModel();
        modelo.setRowCount(0);
        Tela[] telas = FrmTela.gestion.getTelas();
        for (int i = 0; i < FrmTela.gestion.getCantidad(); i++) {
            modelo.addRow(new Object[]{
                telas[i].getTipo(), telas[i].getColor(), telas[i].getMetrosStock()});
        }
    }

    private void actualizarPedidos() {
        DefaultTableModel modelo = (DefaultTableModel) tblPedidos.getModel();
        modelo.setRowCount(0);
        Pedido[] pedidos = gestion.getPedidos();
        for (int i = 0; i < gestion.getCantidad(); i++) {
            modelo.addRow(new Object[]{
                pedidos[i].getNumeroPedido(), pedidos[i].getCliente().getNombres(),
                pedidos[i].getFechaRegistro(), pedidos[i].getFechaEntrega(),
                pedidos[i].calcularTotalPrendas(), pedidos[i].getEstado()});
        }
    }

    // ================= DETALLE =================

    private String codigoDe(String item) {
        return item.substring(0, item.indexOf(" - "));
    }

    private void agregarDetalle() {
        if (cmbModelo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay modelos activos registrados.");
            return;
        }
        if (txtColor.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar el color.");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un numero entero.");
            return;
        }
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.");
            return;
        }
        if (cantidadDetalles >= detalles.length) {
            JOptionPane.showMessageDialog(this, "No se pueden agregar mas detalles.");
            return;
        }

        Prenda prenda = FrmPrendas.gestion.buscarPrenda(
                codigoDe(cmbModelo.getSelectedItem().toString()));

        detalles[cantidadDetalles] = new DetallePedido(prenda,
                txtColor.getText().trim(), cmbTalla.getSelectedItem().toString(),
                cantidad, "");
        cantidadDetalles++;

        ((DefaultTableModel) tblDetalle.getModel()).addRow(new Object[]{
            prenda.getNombre(), txtColor.getText().trim(),
            cmbTalla.getSelectedItem(), cantidad});
        txtCantidad.setText("");
    }

    private void quitarDetalle() {
        if (cantidadDetalles == 0) {
            return;
        }
        cantidadDetalles--;
        detalles[cantidadDetalles] = null;
        ((DefaultTableModel) tblDetalle.getModel()).removeRow(cantidadDetalles);
    }

    // ================= INSUMOS =================

    private void agregarInsumo() {
        if (cmbInsumo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay insumos registrados.");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantInsumo.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un numero entero.");
            return;
        }
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.");
            return;
        }
        if (cantidadInsumos >= codigosInsumos.length) {
            JOptionPane.showMessageDialog(this, "No se pueden agregar mas insumos.");
            return;
        }

        String item = cmbInsumo.getSelectedItem().toString();
        codigosInsumos[cantidadInsumos] = codigoDe(item);
        cantidadesInsumos[cantidadInsumos] = cantidad;
        cantidadInsumos++;

        ((DefaultTableModel) tblInsumos.getModel()).addRow(new Object[]{item, cantidad});
        txtCantInsumo.setText("");
    }

    private void quitarInsumo() {
        if (cantidadInsumos == 0) {
            return;
        }
        cantidadInsumos--;
        codigosInsumos[cantidadInsumos] = null;
        cantidadesInsumos[cantidadInsumos] = 0;
        ((DefaultTableModel) tblInsumos.getModel()).removeRow(cantidadInsumos);
    }

    // ================= SERVICIOS Y PAQUETES =================

    private void agregarServicio() {
        if (cmbServicio.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay servicios activos registrados.");
            return;
        }
        if (cantidadServicios >= serviciosElegidos.length) {
            JOptionPane.showMessageDialog(this, "No se pueden agregar mas servicios.");
            return;
        }
        ServicioAcabado s = FrmServicios.gestion.buscarServicio(
                codigoDe(cmbServicio.getSelectedItem().toString()));
        serviciosElegidos[cantidadServicios] = s;
        cantidadServicios++;
        ((DefaultTableModel) tblExtras.getModel()).addRow(
                new Object[]{"Servicio", s.getCodigo(), s.getNombre()});
    }

    private void agregarPaquete() {
        if (cmbPaquete.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay paquetes activos registrados.");
            return;
        }
        if (cantidadPaquetes >= paquetesElegidos.length) {
            JOptionPane.showMessageDialog(this, "No se pueden agregar mas paquetes.");
            return;
        }
        PaquetePromocional p = FrmPaquetes.gestion.buscarPaquete(
                codigoDe(cmbPaquete.getSelectedItem().toString()));
        paquetesElegidos[cantidadPaquetes] = p;
        cantidadPaquetes++;
        ((DefaultTableModel) tblExtras.getModel()).addRow(
                new Object[]{"Paquete", p.getCodigo(), p.getNombre()});
    }

    // Quita la ultima fila de la tabla de extras (servicio o paquete)
    private void quitarExtra() {
        DefaultTableModel modelo = (DefaultTableModel) tblExtras.getModel();
        int filas = modelo.getRowCount();
        if (filas == 0) {
            return;
        }
        String tipo = modelo.getValueAt(filas - 1, 0).toString();
        if (tipo.equals("Servicio")) {
            cantidadServicios--;
            serviciosElegidos[cantidadServicios] = null;
        } else {
            cantidadPaquetes--;
            paquetesElegidos[cantidadPaquetes] = null;
        }
        modelo.removeRow(filas - 1);
    }

    // ================= REGISTRAR =================

    // Suma las prendas de los pedidos que siguen activos
    private int calcularPrendasComprometidas() {
        int total = 0;
        Pedido[] pedidos = gestion.getPedidos();
        for (int i = 0; i < gestion.getCantidad(); i++) {
            String estado = pedidos[i].getEstado();
            if (!estado.equals("Entregado") && !estado.equals("Cancelado")) {
                total += pedidos[i].calcularTotalPrendas();
            }
        }
        return total;
    }

    private void registrarPedido() {
        if (cmbCliente.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente (registre uno en Clientes).");
            return;
        }
        Cliente cliente = FrmClientes.gestion.buscarCliente(
                codigoDe(cmbCliente.getSelectedItem().toString()));

        LocalDate fechaEntrega = null;
        try {
            fechaEntrega = LocalDate.parse(txtFechaEntrega.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "La fecha debe tener el formato aaaa-mm-dd (ej. 2026-12-20).");
            return;
        }

        int antes = gestion.getCantidad();

        String mensaje = gestion.registrarPedido(
                cliente,
                fechaEntrega,
                detalles,
                cantidadDetalles,
                FrmTela.gestion,
                FrmInsumos.gestion,
                codigosInsumos,
                cantidadesInsumos,
                cantidadInsumos,
                PRENDAS_POR_DIA,
                calcularPrendasComprometidas());

        if (gestion.getCantidad() == antes) {
            // Rechazado: se muestra la causa exacta
            JOptionPane.showMessageDialog(this, mensaje,
                    "Pedido rechazado", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Aceptado: se agregan los servicios y paquetes al pedido
        Pedido nuevo = gestion.getPedidos()[gestion.getCantidad() - 1];
        for (int i = 0; i < cantidadServicios; i++) {
            nuevo.agregarServicio(serviciosElegidos[i]);
        }
        for (int i = 0; i < cantidadPaquetes; i++) {
            nuevo.agregarPaquete(paquetesElegidos[i]);
        }

        JOptionPane.showMessageDialog(this,
                mensaje + "\nN° de pedido: " + nuevo.getNumeroPedido()
                + "\nEstado: " + nuevo.getEstado());
        limpiarTodo();
        actualizarStock();
        actualizarPedidos();
    }

    private void limpiarTodo() {
        txtFechaEntrega.setText("");
        txtColor.setText("");
        txtCantidad.setText("");
        txtCantInsumo.setText("");

        detalles = new DetallePedido[50];
        cantidadDetalles = 0;
        codigosInsumos = new String[50];
        cantidadesInsumos = new int[50];
        cantidadInsumos = 0;
        serviciosElegidos = new ServicioAcabado[10];
        cantidadServicios = 0;
        paquetesElegidos = new PaquetePromocional[10];
        cantidadPaquetes = 0;

        ((DefaultTableModel) tblDetalle.getModel()).setRowCount(0);
        ((DefaultTableModel) tblInsumos.getModel()).setRowCount(0);
        ((DefaultTableModel) tblExtras.getModel()).setRowCount(0);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmPedidos().setVisible(true);
            }
        });
    }
}
