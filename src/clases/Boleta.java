package clases;

import java.time.LocalDate;

public class Boleta extends Comprobante {

    public Boleta(int numero, LocalDate fecha, Pedido pedido) {
        super(numero, fecha, pedido);
    }

    @Override
    public String getTipo() {
        return "Boleta";
    }
}
