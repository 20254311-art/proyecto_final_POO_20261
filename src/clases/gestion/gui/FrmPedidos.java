/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package clases.gestion.gui;

import clases.Cliente;
import clases.DetallePedido;
import clases.Insumo;
import clases.PaquetePromocional;
import clases.Pedido;
import clases.Prenda;
import clases.ServicioAcabado;
import clases.Tela;
import clases.gestion.GestionPedidos;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * RF05: Registro de pedidos de produccion
 *
 * @author Aldo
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

    // Modelos de las tablas
    private DefaultTableModel modeloDetalle;
    private DefaultTableModel modeloInsumos;
    private DefaultTableModel modeloExtras;
    private DefaultTableModel modeloStock;
    private DefaultTableModel modeloPedidos;

    public FrmPedidos() {
        initComponents();
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloDetalle = new DefaultTableModel();
        modeloDetalle.addColumn("Modelo");
        modeloDetalle.addColumn("Color");
        modeloDetalle.addColumn("Talla");
        modeloDetalle.addColumn("Cantidad");
        tblDetalle.setModel(modeloDetalle);

        modeloInsumos = new DefaultTableModel();
        modeloInsumos.addColumn("Insumo");
        modeloInsumos.addColumn("Cantidad");
        tblInsumos.setModel(modeloInsumos);

        modeloExtras = new DefaultTableModel();
        modeloExtras.addColumn("Tipo");
        modeloExtras.addColumn("Codigo");
        modeloExtras.addColumn("Nombre");
        tblExtras.setModel(modeloExtras);

        modeloStock = new DefaultTableModel();
        modeloStock.addColumn("Tipo de tela");
        modeloStock.addColumn("Color");
        modeloStock.addColumn("Metros");
        tblStock.setModel(modeloStock);

        modeloPedidos = new DefaultTableModel();
        modeloPedidos.addColumn("N°");
        modeloPedidos.addColumn("Cliente");
        modeloPedidos.addColumn("Entrega");
        modeloPedidos.addColumn("Prendas");
        modeloPedidos.addColumn("Estado");
        tblPedidos.setModel(modeloPedidos);

        cargarCombos();
        actualizarStock();
        actualizarPedidos();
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

    // RF10: stock de telas por tipo y color antes de registrar
    private void actualizarStock() {
        modeloStock.setRowCount(0);
        Tela[] telas = FrmTela.gestion.getTelas();
        for (int i = 0; i < FrmTela.gestion.getCantidad(); i++) {
            modeloStock.addRow(new Object[]{
                telas[i].getTipo(), telas[i].getColor(), telas[i].getMetrosStock()});
        }
    }

    private void actualizarPedidos() {
        modeloPedidos.setRowCount(0);
        Pedido[] pedidos = gestion.getPedidos();
        for (int i = 0; i < gestion.getCantidad(); i++) {
            modeloPedidos.addRow(new Object[]{
                pedidos[i].getNumeroPedido(), pedidos[i].getCliente().getNombres(),
                pedidos[i].getFechaEntrega(), pedidos[i].calcularTotalPrendas(),
                pedidos[i].getEstado()});
        }
    }

    // Del texto "P001 - Polo basico" saca "P001"
    private String codigoDe(String item) {
        return item.substring(0, item.indexOf(" - "));
    }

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

        modeloDetalle.setRowCount(0);
        modeloInsumos.setRowCount(0);
        modeloExtras.setRowCount(0);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlPrincipal = new javax.swing.JPanel();
        lblCliente = new javax.swing.JLabel();
        cmbCliente = new javax.swing.JComboBox<>();
        lblFecha = new javax.swing.JLabel();
        txtFechaEntrega = new javax.swing.JTextField();
        pnlDetalle = new javax.swing.JPanel();
        lblModelo = new javax.swing.JLabel();
        cmbModelo = new javax.swing.JComboBox<>();
        lblColor = new javax.swing.JLabel();
        txtColor = new javax.swing.JTextField();
        lblTalla = new javax.swing.JLabel();
        cmbTalla = new javax.swing.JComboBox<>();
        lblCantidad = new javax.swing.JLabel();
        txtCantidad = new javax.swing.JTextField();
        btnAgregarDetalle = new javax.swing.JButton();
        btnQuitarDetalle = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        pnlInsumos = new javax.swing.JPanel();
        lblInsumo = new javax.swing.JLabel();
        cmbInsumo = new javax.swing.JComboBox<>();
        lblCantInsumo = new javax.swing.JLabel();
        txtCantInsumo = new javax.swing.JTextField();
        btnAgregarInsumo = new javax.swing.JButton();
        btnQuitarInsumo = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblInsumos = new javax.swing.JTable();
        pnlExtras = new javax.swing.JPanel();
        lblServicio = new javax.swing.JLabel();
        cmbServicio = new javax.swing.JComboBox<>();
        btnAgregarServicio = new javax.swing.JButton();
        lblPaquete = new javax.swing.JLabel();
        cmbPaquete = new javax.swing.JComboBox<>();
        btnAgregarPaquete = new javax.swing.JButton();
        btnQuitarExtra = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblExtras = new javax.swing.JTable();
        pnlStock = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblStock = new javax.swing.JTable();
        btnActualizarStock = new javax.swing.JButton();
        btnRegistrar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblPedidos = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblPedidos = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle(".: Registro de Pedidos de Produccion :.");

        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblCliente.setText("Cliente:");
        pnlPrincipal.add(lblCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 60, 25));
        pnlPrincipal.add(cmbCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 0, 330, 25));

        lblFecha.setText("Fecha de entrega (aaaa-mm-dd):");
        pnlPrincipal.add(lblFecha, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 0, 220, 25));
        pnlPrincipal.add(txtFechaEntrega, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 0, 120, 25));

        pnlDetalle.setBorder(javax.swing.BorderFactory.createTitledBorder("Detalle del pedido (modelo, color, talla y cantidad)"));
        pnlDetalle.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblModelo.setText("Modelo:");
        pnlDetalle.add(lblModelo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 25, 50, 25));
        pnlDetalle.add(cmbModelo, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 25, 180, 25));

        lblColor.setText("Color:");
        pnlDetalle.add(lblColor, new org.netbeans.lib.awtextra.AbsoluteConstraints(255, 25, 40, 25));
        pnlDetalle.add(txtColor, new org.netbeans.lib.awtextra.AbsoluteConstraints(295, 25, 80, 25));

        lblTalla.setText("Talla:");
        pnlDetalle.add(lblTalla, new org.netbeans.lib.awtextra.AbsoluteConstraints(385, 25, 35, 25));

        cmbTalla.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "S", "M", "L", "XL" }));
        pnlDetalle.add(cmbTalla, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 25, 55, 25));

        lblCantidad.setText("Cantidad:");
        pnlDetalle.add(lblCantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(485, 25, 65, 25));
        pnlDetalle.add(txtCantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 25, 55, 25));

        btnAgregarDetalle.setText("Agregar");
        btnAgregarDetalle.addActionListener(this::btnAgregarDetalleActionPerformed);
        pnlDetalle.add(btnAgregarDetalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(615, 25, 90, 25));

        btnQuitarDetalle.setText("Quitar");
        btnQuitarDetalle.addActionListener(this::btnQuitarDetalleActionPerformed);
        pnlDetalle.add(btnQuitarDetalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 25, 70, 25));

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(tblDetalle);

        pnlDetalle.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 60, 765, 105));

        pnlPrincipal.add(pnlDetalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 35, 800, 180));

        pnlInsumos.setBorder(javax.swing.BorderFactory.createTitledBorder("Insumos requeridos"));
        pnlInsumos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblInsumo.setText("Insumo:");
        pnlInsumos.add(lblInsumo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 25, 50, 25));
        pnlInsumos.add(cmbInsumo, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 25, 250, 25));

        lblCantInsumo.setText("Cantidad:");
        pnlInsumos.add(lblCantInsumo, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 25, 65, 25));
        pnlInsumos.add(txtCantInsumo, new org.netbeans.lib.awtextra.AbsoluteConstraints(395, 25, 60, 25));

        btnAgregarInsumo.setText("Agregar");
        btnAgregarInsumo.addActionListener(this::btnAgregarInsumoActionPerformed);
        pnlInsumos.add(btnAgregarInsumo, new org.netbeans.lib.awtextra.AbsoluteConstraints(615, 25, 90, 25));

        btnQuitarInsumo.setText("Quitar");
        btnQuitarInsumo.addActionListener(this::btnQuitarInsumoActionPerformed);
        pnlInsumos.add(btnQuitarInsumo, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 25, 70, 25));

        tblInsumos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(tblInsumos);

        pnlInsumos.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 60, 765, 85));

        pnlPrincipal.add(pnlInsumos, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 225, 800, 160));

        pnlExtras.setBorder(javax.swing.BorderFactory.createTitledBorder("Servicios de acabado y paquetes"));
        pnlExtras.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblServicio.setText("Servicio:");
        pnlExtras.add(lblServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 25, 55, 25));
        pnlExtras.add(cmbServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 25, 140, 25));

        btnAgregarServicio.setText("Agregar");
        btnAgregarServicio.addActionListener(this::btnAgregarServicioActionPerformed);
        pnlExtras.add(btnAgregarServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(215, 25, 90, 25));

        lblPaquete.setText("Paquete:");
        pnlExtras.add(lblPaquete, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 25, 55, 25));
        pnlExtras.add(cmbPaquete, new org.netbeans.lib.awtextra.AbsoluteConstraints(375, 25, 140, 25));

        btnAgregarPaquete.setText("Agregar");
        btnAgregarPaquete.addActionListener(this::btnAgregarPaqueteActionPerformed);
        pnlExtras.add(btnAgregarPaquete, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 25, 90, 25));

        btnQuitarExtra.setText("Quitar");
        btnQuitarExtra.addActionListener(this::btnQuitarExtraActionPerformed);
        pnlExtras.add(btnQuitarExtra, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 25, 70, 25));

        tblExtras.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane3.setViewportView(tblExtras);

        pnlExtras.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 60, 765, 85));

        pnlPrincipal.add(pnlExtras, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 395, 800, 160));

        pnlStock.setBorder(javax.swing.BorderFactory.createTitledBorder("Stock de telas por tipo y color"));
        pnlStock.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblStock.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane4.setViewportView(tblStock);

        pnlStock.add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 25, 370, 150));

        btnActualizarStock.setText("Actualizar stock y listas");
        btnActualizarStock.addActionListener(this::btnActualizarStockActionPerformed);
        pnlStock.add(btnActualizarStock, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 185, 200, 25));

        pnlPrincipal.add(pnlStock, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 35, 400, 225));

        btnRegistrar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRegistrar.setText("Registrar pedido");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);
        pnlPrincipal.add(btnRegistrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 270, 195, 35));

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        pnlPrincipal.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(1025, 270, 195, 35));

        lblPedidos.setText("Pedidos registrados");
        pnlPrincipal.add(lblPedidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 315, 200, 20));

        tblPedidos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane5.setViewportView(tblPedidos);

        pnlPrincipal.add(jScrollPane5, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 340, 400, 215));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(pnlPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(pnlPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAgregarDetalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarDetalleActionPerformed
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
        Prenda prenda = FrmPrendas.gestion.buscarPrenda(codigoDe(cmbModelo.getSelectedItem().toString()));
        String color = txtColor.getText().trim();
        String talla = cmbTalla.getSelectedItem().toString();

        detalles[cantidadDetalles] = new DetallePedido(prenda, color, talla, cantidad, "");
        cantidadDetalles++;
        modeloDetalle.addRow(new Object[]{ prenda.getNombre(), color, talla, cantidad });
        txtCantidad.setText("");
    }//GEN-LAST:event_btnAgregarDetalleActionPerformed

    private void btnQuitarDetalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarDetalleActionPerformed
        if (cantidadDetalles == 0) {
            return;
        }
        cantidadDetalles--;
        detalles[cantidadDetalles] = null;
        modeloDetalle.removeRow(cantidadDetalles);
    }//GEN-LAST:event_btnQuitarDetalleActionPerformed

    private void btnAgregarInsumoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarInsumoActionPerformed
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
        modeloInsumos.addRow(new Object[]{ item, cantidad });
        txtCantInsumo.setText("");
    }//GEN-LAST:event_btnAgregarInsumoActionPerformed

    private void btnQuitarInsumoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarInsumoActionPerformed
        if (cantidadInsumos == 0) {
            return;
        }
        cantidadInsumos--;
        codigosInsumos[cantidadInsumos] = null;
        cantidadesInsumos[cantidadInsumos] = 0;
        modeloInsumos.removeRow(cantidadInsumos);
    }//GEN-LAST:event_btnQuitarInsumoActionPerformed

    private void btnAgregarServicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarServicioActionPerformed
        if (cmbServicio.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay servicios activos registrados.");
            return;
        }
        if (cantidadServicios >= serviciosElegidos.length) {
            JOptionPane.showMessageDialog(this, "No se pueden agregar mas servicios.");
            return;
        }
        ServicioAcabado s = FrmServicios.gestion.buscarServicio(codigoDe(cmbServicio.getSelectedItem().toString()));
        serviciosElegidos[cantidadServicios] = s;
        cantidadServicios++;
        modeloExtras.addRow(new Object[]{ "Servicio", s.getCodigo(), s.getNombre() });
    }//GEN-LAST:event_btnAgregarServicioActionPerformed

    private void btnAgregarPaqueteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarPaqueteActionPerformed
        if (cmbPaquete.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay paquetes activos registrados.");
            return;
        }
        if (cantidadPaquetes >= paquetesElegidos.length) {
            JOptionPane.showMessageDialog(this, "No se pueden agregar mas paquetes.");
            return;
        }
        PaquetePromocional p = FrmPaquetes.gestion.buscarPaquete(codigoDe(cmbPaquete.getSelectedItem().toString()));
        paquetesElegidos[cantidadPaquetes] = p;
        cantidadPaquetes++;
        modeloExtras.addRow(new Object[]{ "Paquete", p.getCodigo(), p.getNombre() });
    }//GEN-LAST:event_btnAgregarPaqueteActionPerformed

    private void btnQuitarExtraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarExtraActionPerformed
        int filas = modeloExtras.getRowCount();
        if (filas == 0) {
            return;
        }
        String tipo = modeloExtras.getValueAt(filas - 1, 0).toString();
        if (tipo.equals("Servicio")) {
            cantidadServicios--;
            serviciosElegidos[cantidadServicios] = null;
        } else {
            cantidadPaquetes--;
            paquetesElegidos[cantidadPaquetes] = null;
        }
        modeloExtras.removeRow(filas - 1);
    }//GEN-LAST:event_btnQuitarExtraActionPerformed

    private void btnActualizarStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarStockActionPerformed
        cargarCombos();
        actualizarStock();
        actualizarPedidos();
    }//GEN-LAST:event_btnActualizarStockActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        if (cmbCliente.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente (registre uno en Clientes).");
            return;
        }
        Cliente cliente = FrmClientes.gestion.buscarCliente(codigoDe(cmbCliente.getSelectedItem().toString()));

        LocalDate fechaEntrega;
        try {
            fechaEntrega = LocalDate.parse(txtFechaEntrega.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "La fecha debe tener el formato aaaa-mm-dd (ej. 2026-12-20).");
            return;
        }

        int antes = gestion.getCantidad();

        String mensaje = gestion.registrarPedido(cliente, fechaEntrega, detalles, cantidadDetalles,
                FrmTela.gestion, FrmInsumos.gestion, codigosInsumos, cantidadesInsumos,
                cantidadInsumos, PRENDAS_POR_DIA, calcularPrendasComprometidas());

        if (gestion.getCantidad() == antes) {
            // Rechazado: se muestra la causa exacta
            JOptionPane.showMessageDialog(this, mensaje, "Pedido rechazado", JOptionPane.ERROR_MESSAGE);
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

        // RF06: se guardan los insumos (se descuentan en el corte)
        nuevo.asignarInsumos(codigosInsumos, cantidadesInsumos, cantidadInsumos);
        // RF08: se guarda el ejecutivo que vendio el pedido
        nuevo.setEjecutivo(FrmPrincipal.empleadoActual);

        JOptionPane.showMessageDialog(this, mensaje + "\nN° de pedido: " + nuevo.getNumeroPedido()
                + "\nEstado: " + nuevo.getEstado());
        limpiarTodo();
        actualizarStock();
        actualizarPedidos();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarTodo();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        // Siempre se empieza por el login (asi se sabe quien es el usuario)
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmLogin().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizarStock;
    private javax.swing.JButton btnAgregarDetalle;
    private javax.swing.JButton btnAgregarInsumo;
    private javax.swing.JButton btnAgregarPaquete;
    private javax.swing.JButton btnAgregarServicio;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnQuitarDetalle;
    private javax.swing.JButton btnQuitarExtra;
    private javax.swing.JButton btnQuitarInsumo;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cmbCliente;
    private javax.swing.JComboBox<String> cmbInsumo;
    private javax.swing.JComboBox<String> cmbModelo;
    private javax.swing.JComboBox<String> cmbPaquete;
    private javax.swing.JComboBox<String> cmbServicio;
    private javax.swing.JComboBox<String> cmbTalla;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JLabel lblCantInsumo;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblColor;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblInsumo;
    private javax.swing.JLabel lblModelo;
    private javax.swing.JLabel lblPaquete;
    private javax.swing.JLabel lblPedidos;
    private javax.swing.JLabel lblServicio;
    private javax.swing.JLabel lblTalla;
    private javax.swing.JPanel pnlDetalle;
    private javax.swing.JPanel pnlExtras;
    private javax.swing.JPanel pnlInsumos;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JPanel pnlStock;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JTable tblExtras;
    private javax.swing.JTable tblInsumos;
    private javax.swing.JTable tblPedidos;
    private javax.swing.JTable tblStock;
    private javax.swing.JTextField txtCantInsumo;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtColor;
    private javax.swing.JTextField txtFechaEntrega;
    // End of variables declaration//GEN-END:variables
}
