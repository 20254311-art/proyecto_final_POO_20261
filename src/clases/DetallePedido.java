/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package clases;

public class DetallePedido {

    protected Prenda prenda;
    protected String color;
    protected String talla;
    protected int cantidad;
    protected String adicional;

    public DetallePedido(Prenda prenda, String color,
            String talla, int cantidad, String adicional) {

        this.prenda = prenda;
        this.color = color;
        this.talla = talla;
        this.cantidad = cantidad;
        this.adicional = adicional;
    }

    public Prenda getPrenda() {
        return prenda;
    }

    public void setPrenda(Prenda prenda) {
        this.prenda = prenda;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getAdicional() {
        return adicional;
    }

    public void setAdicional(String adicional) {
        this.adicional = adicional;
    }

    public double calcularConsumoTela() {
        return prenda.obtenerConsumo(talla) * cantidad * 1.05;
    }

    public double calcularCostoProduccion() {
        return prenda.calcularCostoProduccion(talla) * cantidad;
    }
}
