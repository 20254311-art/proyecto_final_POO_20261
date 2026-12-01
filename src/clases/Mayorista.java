/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases;

/**
 *
 * @author USER
 */
public class Mayorista extends Cliente{

    public Mayorista(String documento, String nombres, String telefono, String correo, String direccion) {
        super(documento, nombres, telefono, correo, direccion);
    }

    @Override
    public double calcularDescuento(int cantidadPrendas) {
        if (cantidadPrendas >= 200){
            return 0;
        }
        return 0;
    }
    
    
    
}
