package clases;

// Interfaz: todo comprobante debe saber calcular estos montos
public interface Facturable {

    double calcularSubtotal();

    double calcularIGV();

    double calcularTotal();

    double calcularSaldo();
}
