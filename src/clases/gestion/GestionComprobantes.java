package clases.gestion;

import clases.Boleta;
import clases.Comprobante;
import clases.Factura;
import clases.Pedido;
import java.time.LocalDate;

public class GestionComprobantes {

    private Comprobante[] comprobantes;
    private int cantidad;
    private int siguienteNumero;

    public GestionComprobantes() {
        comprobantes = new Comprobante[100];
        cantidad = 0;
        siguienteNumero = 1;
    }

    // Emite una Boleta o Factura y despacha el pedido (RF07 + despacho RF06)
    public String emitirComprobante(Pedido pedido, String tipo, String ruc, String razonSocial) {

        if (pedido == null) {
            return "Debe seleccionar un pedido.";
        }

        if (!pedido.getEstado().equals("Listo para Despacho")) {
            return "Solo se factura un pedido en estado Listo para Despacho.";
        }

        if (cantidad >= comprobantes.length) {
            return "No hay espacio para mas comprobantes.";
        }

        Comprobante nuevo;

        if (tipo.equals("Factura")) {
            if (ruc.length() != 11) {
                return "Para Factura el RUC debe tener 11 digitos.";
            }
            try {
                Long.parseLong(ruc);
            } catch (NumberFormatException ex) {
                return "El RUC solo debe tener numeros.";
            }
            if (razonSocial.isEmpty()) {
                return "Para Factura debe ingresar la razon social.";
            }
            nuevo = new Factura(ruc, razonSocial, siguienteNumero, LocalDate.now(), pedido);
        } else {
            nuevo = new Boleta(siguienteNumero, LocalDate.now(), pedido);
        }

        comprobantes[cantidad] = nuevo;
        cantidad++;
        siguienteNumero++;

        // Se despacha el pedido
        pedido.setComprobante(nuevo);
        pedido.setFechaDespacho(LocalDate.now());
        pedido.cambiarEstado("Entregado");
        pedido.agregarHistorial(nuevo.getTipo() + " N° " + nuevo.getNumero() + " emitida");

        return "OK";
    }

    public Comprobante[] getComprobantes() {
        return comprobantes;
    }

    public int getCantidad() {
        return cantidad;
    }
}
