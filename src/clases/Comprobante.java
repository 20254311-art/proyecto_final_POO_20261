package clases;

import java.time.LocalDate;

public abstract class Comprobante implements Facturable {

    protected int numero;
    protected LocalDate fecha;
    protected Pedido pedido;

    public Comprobante(int numero, LocalDate fecha, Pedido pedido) {
        this.numero = numero;
        this.fecha = fecha;
        this.pedido = pedido;
    }

    // Cada subclase dice si es Boleta o Factura
    public abstract String getTipo();

    @Override
    public double calcularSubtotal() {
        return pedido.calcularSubtotal();
    }

    @Override
    public double calcularIGV() {
        return pedido.calcularIGV();
    }

    @Override
    public double calcularTotal() {
        return pedido.calcularTotal();
    }

    @Override
    public double calcularSaldo() {
        return calcularTotal() - pedido.getAdelanto();
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    @Override
    public String toString() {
        return getTipo() + " | N° " + numero + " | Pedido " + pedido.getNumeroPedido()
                + " | Total: " + calcularTotal();
    }
}
