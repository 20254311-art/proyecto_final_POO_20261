/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases;

/**
 *
 * @author USER
 */
public class Institucional extends Cliente {
    
    protected boolean tieneLogo;

    public Institucional(boolean tieneLogo, String documento, String nombres, String telefono, String correo, String direccion) {
        super(documento, nombres, telefono, correo, direccion);
        this.tieneLogo = tieneLogo;
    }

    public boolean isTieneLogo() {
        return tieneLogo;
    }

    public void setTieneLogo(boolean tieneLogo) {
        this.tieneLogo = tieneLogo;
    }
    
    @Override
    public double calcularDescuento(int cantidadPrendas) {
        return 0;
    }
    
    
    
}
