package clases.gestion.gui;

import clases.Comprobante;
import clases.DetallePedido;
import clases.Factura;
import clases.PaquetePromocional;
import clases.Pedido;
import clases.ServicioAcabado;
import clases.gestion.GestionComprobantes;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * RF07: Facturacion automatica al momento del despacho
 */
public class FrmFacturacion extends javax.swing.JFrame {

    public static GestionComprobantes gestion = new GestionComprobantes();

    private DefaultTableModel modeloPedidos;
    private DefaultTableModel modeloDetalle;
    private DefaultTableModel modeloComprobantes;

    public FrmFacturacion() {
        initComponents();
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);

        modeloPedidos = new DefaultTableModel();
        modeloPedidos.addColumn("N° Pedido");
        modeloPedidos.addColumn("Cliente");
        modeloPedidos.addColumn("Documento");
        modeloPedidos.addColumn("Total");
        modeloPedidos.addColumn("Adelanto");
        modeloPedidos.addColumn("Saldo");
        tblPedidos.setModel(modeloPedidos);

        modeloDetalle = new DefaultTableModel();
        modeloDetalle.addColumn("Concepto");
        modeloDetalle.addColumn("Cantidad");
        modeloDetalle.addColumn("Precio unit.");
        modeloDetalle.addColumn("Importe");
        tblDetalle.setModel(modeloDetalle);

        modeloComprobantes = new DefaultTableModel();
        modeloComprobantes.addColumn("N°");
        modeloComprobantes.addColumn("Tipo");
        modeloComprobantes.addColumn("Pedido");
        modeloComprobantes.addColumn("Cliente");
        modeloComprobantes.addColumn("Fecha");
        modeloComprobantes.addColumn("Total");
        tblComprobantes.setModel(modeloComprobantes);

        listarPedidos();
        listarComprobantes();
    }

    double redondear(double numero) {
        return Math.round(numero * 100) / 100.0;
    }

    // Solo los pedidos listos para despacho se pueden facturar
    void listarPedidos() {
        modeloPedidos.setRowCount(0);
        for (int i = 0; i < FrmPedidos.gestion.getCantidad(); i++) {
            Pedido p = FrmPedidos.gestion.getPedidos()[i];
            if (p.getEstado().equals("Listo para Despacho")) {
                Object[] fila = {
                    p.getNumeroPedido(),
                    p.getCliente().getNombres(),
                    p.getCliente().getDocumento(),
                    redondear(p.calcularTotal()),
                    p.getAdelanto(),
                    redondear(p.calcularTotal() - p.getAdelanto())
                };
                modeloPedidos.addRow(fila);
            }
        }
    }

    void listarComprobantes() {
        modeloComprobantes.setRowCount(0);
        for (int i = 0; i < gestion.getCantidad(); i++) {
            Comprobante c = gestion.getComprobantes()[i];
            Object[] fila = {
                c.getNumero(),
                c.getTipo(),
                c.getPedido().getNumeroPedido(),
                c.getPedido().getCliente().getNombres(),
                c.getFecha(),
                redondear(c.calcularTotal())
            };
            modeloComprobantes.addRow(fila);
        }
    }

    // Llena la tabla con el detalle de cada concepto del pedido
    void mostrarDetalle(Pedido p) {
        modeloDetalle.setRowCount(0);
        int totalPrendas = p.calcularTotalPrendas();

        DetallePedido[] det = p.getDetalles();
        for (int i = 0; i < p.getCantidadDetalles(); i++) {
            Object[] fila = {
                det[i].getPrenda().getNombre() + " " + det[i].getColor() + " talla " + det[i].getTalla(),
                det[i].getCantidad(),
                det[i].getPrenda().getPrecioVenta(),
                redondear(det[i].getPrenda().getPrecioVenta() * det[i].getCantidad())
            };
            modeloDetalle.addRow(fila);
        }

        // Descuento segun el tipo de cliente (polimorfismo)
        modeloDetalle.addRow(new Object[]{ "Descuento por tipo de cliente", "", "", -redondear(p.calcularDescuento()) });

        ServicioAcabado[] serv = p.getServicios();
        for (int i = 0; i < p.getCantidadServicios(); i++) {
            Object[] fila = {
                "Servicio: " + serv[i].getNombre(),
                totalPrendas,
                serv[i].getPrecioPorPrenda(),
                redondear(serv[i].calcularCosto(totalPrendas))
            };
            modeloDetalle.addRow(fila);
        }

        PaquetePromocional[] paq = p.getPaquetes();
        for (int i = 0; i < p.getCantidadPaquetes(); i++) {
            Object[] fila = {
                "Paquete: " + paq[i].getNombre(),
                1,
                paq[i].getPrecioPromocional(),
                paq[i].getPrecioPromocional()
            };
            modeloDetalle.addRow(fila);
        }

        modeloDetalle.addRow(new Object[]{ "SUBTOTAL", "", "", redondear(p.calcularSubtotal()) });
        modeloDetalle.addRow(new Object[]{ "IGV (18%)", "", "", redondear(p.calcularIGV()) });
        modeloDetalle.addRow(new Object[]{ "TOTAL", "", "", redondear(p.calcularTotal()) });
        modeloDetalle.addRow(new Object[]{ "Adelanto descontado", "", "", -p.getAdelanto() });
        modeloDetalle.addRow(new Object[]{ "SALDO A PAGAR", "", "", redondear(p.calcularTotal() - p.getAdelanto()) });
    }

    void emitir(String tipo) {
        if (txtNumero.getText().trim().equals("")) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido de la tabla");
            return;
        }
        Pedido p = FrmPedidos.gestion.buscarPedido(Integer.parseInt(txtNumero.getText().trim()));

        String ruc = txtRuc.getText().trim();
        String razon = txtRazonSocial.getText().trim();

        String mensaje = gestion.emitirComprobante(p, tipo, ruc, razon);

        if (mensaje.equals("OK")) {
            Comprobante c = p.getComprobante();
            String texto = c.getTipo() + " N° " + c.getNumero() + " emitida\n"
                    + "Pedido N° " + p.getNumeroPedido() + "\n";
            if (c instanceof Factura) {
                Factura f = (Factura) c;
                texto = texto + "RUC: " + f.getRuc() + " - " + f.getRazonSocial() + "\n";
            }
            texto = texto + "Subtotal: S/ " + redondear(c.calcularSubtotal()) + "\n"
                    + "IGV: S/ " + redondear(c.calcularIGV()) + "\n"
                    + "Total: S/ " + redondear(c.calcularTotal()) + "\n"
                    + "Adelanto: S/ " + p.getAdelanto() + "\n"
                    + "Saldo a pagar: S/ " + redondear(c.calcularSaldo()) + "\n"
                    + "El pedido paso a Entregado.";
            lblComprobante.setText(c.getTipo() + " N° " + c.getNumero() + " - Pedido " + p.getNumeroPedido());
            mostrarDetalle(p);
            JOptionPane.showMessageDialog(this, texto);
            txtNumero.setText("");
            txtRuc.setText("");
            txtRazonSocial.setText("");
            listarPedidos();
            listarComprobantes();
        } else {
            JOptionPane.showMessageDialog(this, mensaje, "No se pudo emitir", JOptionPane.ERROR_MESSAGE);
        }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPedidos = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblComprobantes = new javax.swing.JTable();
        lblNumero = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        lblRuc = new javax.swing.JLabel();
        txtRuc = new javax.swing.JTextField();
        lblRazonSocial = new javax.swing.JLabel();
        txtRazonSocial = new javax.swing.JTextField();
        btnBoleta = new javax.swing.JButton();
        btnFactura = new javax.swing.JButton();
        lblComprobante = new javax.swing.JLabel();
        lblPedidos = new javax.swing.JLabel();
        lblComprobantes = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle(".: Facturacion y Despacho :.");

        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblPedidos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblPedidos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPedidosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPedidos);

        pnlPrincipal.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 35, 560, 160));

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(tblDetalle);

        pnlPrincipal.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 35, 520, 505));

        tblComprobantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblComprobantes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblComprobantesMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblComprobantes);

        pnlPrincipal.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 390, 560, 150));

        lblNumero.setText("N° Pedido");
        pnlPrincipal.add(lblNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, 100, 25));

        txtNumero.setEditable(false);
        pnlPrincipal.add(txtNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 210, 80, 25));

        lblRuc.setText("RUC (Factura)");
        pnlPrincipal.add(lblRuc, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 245, 100, 25));
        pnlPrincipal.add(txtRuc, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 245, 150, 25));

        lblRazonSocial.setText("Razon social");
        pnlPrincipal.add(lblRazonSocial, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, 100, 25));
        pnlPrincipal.add(txtRazonSocial, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 280, 250, 25));

        btnBoleta.setText("Emitir Boleta");
        btnBoleta.addActionListener(this::btnBoletaActionPerformed);
        pnlPrincipal.add(btnBoleta, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, 170, 30));

        btnFactura.setText("Emitir Factura");
        btnFactura.addActionListener(this::btnFacturaActionPerformed);
        pnlPrincipal.add(btnFactura, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 320, 170, 30));

        lblComprobante.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblComprobante.setText("Detalle de la cuenta");
        pnlPrincipal.add(lblComprobante, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 10, 450, 20));

        lblPedidos.setText("Pedidos listos para despacho");
        pnlPrincipal.add(lblPedidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 300, 20));

        lblComprobantes.setText("Comprobantes emitidos (clic para ver detalle)");
        pnlPrincipal.add(lblComprobantes, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 365, 350, 20));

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

    private void tblPedidosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPedidosMouseClicked
        int fila = tblPedidos.getSelectedRow();
        if (fila == -1) {
            return;
        }
        txtNumero.setText("" + tblPedidos.getValueAt(fila, 0));
        Pedido p = FrmPedidos.gestion.buscarPedido(Integer.parseInt(txtNumero.getText()));

        // Si el cliente tiene RUC se llena solo
        if (p.getCliente().getDocumento().length() == 11) {
            txtRuc.setText(p.getCliente().getDocumento());
            txtRazonSocial.setText(p.getCliente().getNombres());
        } else {
            txtRuc.setText("");
            txtRazonSocial.setText("");
        }
        lblComprobante.setText("Vista previa - Pedido " + p.getNumeroPedido());
        mostrarDetalle(p);
    }//GEN-LAST:event_tblPedidosMouseClicked

    private void tblComprobantesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseClicked
        int fila = tblComprobantes.getSelectedRow();
        if (fila == -1) {
            return;
        }
        Comprobante c = gestion.getComprobantes()[fila];
        lblComprobante.setText(c.getTipo() + " N° " + c.getNumero() + " - Pedido " + c.getPedido().getNumeroPedido());
        mostrarDetalle(c.getPedido());
    }//GEN-LAST:event_tblComprobantesMouseClicked

    private void btnBoletaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBoletaActionPerformed
        emitir("Boleta");
    }//GEN-LAST:event_btnBoletaActionPerformed

    private void btnFacturaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacturaActionPerformed
        emitir("Factura");
    }//GEN-LAST:event_btnFacturaActionPerformed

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
    private javax.swing.JButton btnBoleta;
    private javax.swing.JButton btnFactura;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblComprobante;
    private javax.swing.JLabel lblComprobantes;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblPedidos;
    private javax.swing.JLabel lblRazonSocial;
    private javax.swing.JLabel lblRuc;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JTable tblComprobantes;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JTable tblPedidos;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtRazonSocial;
    private javax.swing.JTextField txtRuc;
    // End of variables declaration//GEN-END:variables
}
