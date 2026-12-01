/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package clases;

import java.time.LocalDate;

public class Pedido {

    protected int numeroPedido;
    protected LocalDate fechaRegistro;
    protected LocalDate fechaEntrega;
    protected Cliente cliente;
    protected String estado;

    protected DetallePedido[] detalles;
    protected int cantidadDetalles;

    // Servicios de acabado y paquetes solicitados
    protected ServicioAcabado[] servicios;
    protected int cantidadServicios;
    protected PaquetePromocional[] paquetes;
    protected int cantidadPaquetes;

    // ===== RF06: insumos que usa el pedido (se descuentan en el corte) =====
    protected String[] codigosInsumos;
    protected int[] cantidadesInsumos;
    protected int cantidadInsumos;

    // ===== RF06: adelanto e historial =====
    protected double adelanto;
    protected String estadoAdelanto; // Pendiente, Pagado, Devuelto, Retenido
    protected String[] historial;
    protected int cantidadHistorial;

    // ===== RF06: prendas defectuosas por talla (control de calidad) =====
    protected int defectuosasS;
    protected int defectuosasM;
    protected int defectuosasL;
    protected int defectuosasXL;

    // ===== RF07 y RF08 =====
    protected Empleado ejecutivo;       // quien registro el pedido
    protected Empleado jefeProduccion;  // quien registro el corte
    protected LocalDate fechaDespacho;
    protected Comprobante comprobante;

    public Pedido(int numeroPedido, LocalDate fechaRegistro,
            LocalDate fechaEntrega, Cliente cliente,
            DetallePedido[] detalles, int cantidadDetalles) {

        this.numeroPedido = numeroPedido;
        this.fechaRegistro = fechaRegistro;
        this.fechaEntrega = fechaEntrega;
        this.cliente = cliente;
        this.detalles = detalles;
        this.cantidadDetalles = cantidadDetalles;
        this.estado = "Registrado";

        this.servicios = new ServicioAcabado[10];
        this.cantidadServicios = 0;
        this.paquetes = new PaquetePromocional[10];
        this.cantidadPaquetes = 0;

        this.codigosInsumos = new String[50];
        this.cantidadesInsumos = new int[50];
        this.cantidadInsumos = 0;

        this.adelanto = 0;
        this.estadoAdelanto = "Pendiente";
        this.historial = new String[50];
        this.cantidadHistorial = 0;

        agregarHistorial("Registrado");
    }

    // Agrega un servicio de acabado al pedido
    public boolean agregarServicio(ServicioAcabado servicio) {
        if (servicio == null || cantidadServicios >= servicios.length) {
            return false;
        }
        servicios[cantidadServicios] = servicio;
        cantidadServicios++;
        return true;
    }

    // Agrega un paquete promocional al pedido
    public boolean agregarPaquete(PaquetePromocional paquete) {
        if (paquete == null || cantidadPaquetes >= paquetes.length) {
            return false;
        }
        paquetes[cantidadPaquetes] = paquete;
        cantidadPaquetes++;
        return true;
    }

    // Guarda los insumos que se eligieron al registrar el pedido
    public void asignarInsumos(String[] codigos, int[] cantidades, int cantidad) {
        for (int i = 0; i < cantidad && i < codigosInsumos.length; i++) {
            codigosInsumos[i] = codigos[i];
            cantidadesInsumos[i] = cantidades[i];
        }
        cantidadInsumos = cantidad;
    }

    // Agrega una linea al historial: fecha - texto
    public void agregarHistorial(String texto) {
        if (cantidadHistorial < historial.length) {
            historial[cantidadHistorial] = LocalDate.now() + " - " + texto;
            cantidadHistorial++;
        }
    }

    // Cambia el estado y lo guarda en el historial
    public void cambiarEstado(String nuevoEstado) {
        estado = nuevoEstado;
        agregarHistorial(nuevoEstado);
    }

    // Un pedido Entregado o Cancelado ya no se puede modificar
    public boolean esModificable() {
        return !estado.equals("Entregado") && !estado.equals("Cancelado");
    }

    // Revisa si el pedido tiene estampado o bordado (en servicios o en paquetes)
    public boolean tieneEstampadoOBordado() {
        for (int i = 0; i < cantidadServicios; i++) {
            String nombre = servicios[i].getNombre().toLowerCase();
            if (nombre.contains("estampado") || nombre.contains("bordado")) {
                return true;
            }
        }
        for (int i = 0; i < cantidadPaquetes; i++) {
            ServicioAcabado[] serv = paquetes[i].getServicios();
            for (int j = 0; j < paquetes[i].getCantidadServicios(); j++) {
                String nombre = serv[j].getNombre().toLowerCase();
                if (nombre.contains("estampado") || nombre.contains("bordado")) {
                    return true;
                }
            }
        }
        return false;
    }

    public void registrarDefectuosas(int s, int m, int l, int xl) {
        defectuosasS += s;
        defectuosasM += m;
        defectuosasL += l;
        defectuosasXL += xl;
    }

    public int getTotalDefectuosas() {
        return defectuosasS + defectuosasM + defectuosasL + defectuosasXL;
    }

    // ===================== CALCULOS RF07 =====================

    // precio x cantidad de todas las prendas
    public double calcularSubtotalPrendas() {
        double total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            total += detalles[i].getPrenda().getPrecioVenta() * detalles[i].getCantidad();
        }
        return total;
    }

    // Polimorfismo: cada tipo de cliente da su propio descuento
    public double calcularDescuento() {
        double porcentaje = cliente.calcularDescuento(calcularTotalPrendas());
        return calcularSubtotalPrendas() * porcentaje;
    }

    // servicios: precio por prenda x total de prendas
    public double calcularTotalServicios() {
        double total = 0;
        for (int i = 0; i < cantidadServicios; i++) {
            total += servicios[i].calcularCosto(calcularTotalPrendas());
        }
        return total;
    }

    // paquetes: precio promocional cerrado
    public double calcularTotalPaquetes() {
        double total = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            total += paquetes[i].getPrecioPromocional();
        }
        return total;
    }

    public double calcularSubtotal() {
        return calcularSubtotalPrendas() - calcularDescuento()
                + calcularTotalServicios() + calcularTotalPaquetes();
    }

    public double calcularIGV() {
        return calcularSubtotal() * 0.18;
    }

    public double calcularTotal() {
        return calcularSubtotal() + calcularIGV();
    }

    // ===================== GETTERS Y SETTERS =====================

    public ServicioAcabado[] getServicios() {
        return servicios;
    }

    public int getCantidadServicios() {
        return cantidadServicios;
    }

    public PaquetePromocional[] getPaquetes() {
        return paquetes;
    }

    public int getCantidadPaquetes() {
        return cantidadPaquetes;
    }

    public int getNumeroPedido() {
        return numeroPedido;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public DetallePedido[] getDetalles() {
        return detalles;
    }

    public int getCantidadDetalles() {
        return cantidadDetalles;
    }

    public String[] getCodigosInsumos() {
        return codigosInsumos;
    }

    public int[] getCantidadesInsumos() {
        return cantidadesInsumos;
    }

    public int getCantidadInsumos() {
        return cantidadInsumos;
    }

    public double getAdelanto() {
        return adelanto;
    }

    public void setAdelanto(double adelanto) {
        this.adelanto = adelanto;
    }

    public String getEstadoAdelanto() {
        return estadoAdelanto;
    }

    public void setEstadoAdelanto(String estadoAdelanto) {
        this.estadoAdelanto = estadoAdelanto;
    }

    public String[] getHistorial() {
        return historial;
    }

    public int getCantidadHistorial() {
        return cantidadHistorial;
    }

    public int getDefectuosasS() {
        return defectuosasS;
    }

    public int getDefectuosasM() {
        return defectuosasM;
    }

    public int getDefectuosasL() {
        return defectuosasL;
    }

    public int getDefectuosasXL() {
        return defectuosasXL;
    }

    public Empleado getEjecutivo() {
        return ejecutivo;
    }

    public void setEjecutivo(Empleado ejecutivo) {
        this.ejecutivo = ejecutivo;
    }

    public Empleado getJefeProduccion() {
        return jefeProduccion;
    }

    public void setJefeProduccion(Empleado jefeProduccion) {
        this.jefeProduccion = jefeProduccion;
    }

    public LocalDate getFechaDespacho() {
        return fechaDespacho;
    }

    public void setFechaDespacho(LocalDate fechaDespacho) {
        this.fechaDespacho = fechaDespacho;
    }

    public Comprobante getComprobante() {
        return comprobante;
    }

    public void setComprobante(Comprobante comprobante) {
        this.comprobante = comprobante;
    }

    public int calcularTotalPrendas() {

        int total = 0;

        for (int i = 0; i < cantidadDetalles; i++) {
            total += detalles[i].getCantidad();
        }

        return total;
    }

    public double calcularConsumoTotalTela() {

        double total = 0;

        for (int i = 0; i < cantidadDetalles; i++) {
            total += detalles[i].calcularConsumoTela();
        }

        return total;
    }
}
