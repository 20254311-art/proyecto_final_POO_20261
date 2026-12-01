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
