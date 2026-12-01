package clases;

import java.time.LocalDate;

public class Factura extends Comprobante {

    protected String ruc;
    protected String razonSocial;

    public Factura(String ruc, String razonSocial, int numero, LocalDate fecha, Pedido pedido) {
        super(numero, fecha, pedido);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    @Override
    public String getTipo() {
        return "Factura";
    }
}
