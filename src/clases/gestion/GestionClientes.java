
package clases.gestion;

import clases.Cliente;
import clases.Institucional;
import clases.Mayorista;
import clases.Minorista;

public class GestionClientes {
    
    private Cliente[] clientes;
    private int cantidad;
    
    public GestionClientes(int capacidad) {
        clientes = new Cliente[capacidad];
        cantidad = 0;
    }
    
    public boolean registrarCliente(Cliente nuevo){
        if (nuevo == null || cantidad == clientes.length) {
            return false;
        }
        
        for (int i = 0; i < cantidad; i++){
            if (clientes[i].getDocumento().equals(nuevo.getDocumento())) {
                return false;
            }
        }
        
        clientes[cantidad] = nuevo;
        cantidad++;
        
        return true;
    }
    
    public Cliente buscarCliente(String documento){
        for (int i = 0; i < cantidad; i++){
            if (clientes[i].getDocumento().equals(documento)) {
                return clientes[i];
            }
        }
        return null;
    }
    
    public boolean modificarCliente(String documento, Cliente actualizado){
        if (actualizado == null) {
            return false;
        }

        Cliente cliente = buscarCliente(documento);

        if (cliente == null) {
            return false;
        }

        for (int i = 0; i < cantidad; i++) {

            if (clientes[i] != cliente) {

                if (clientes[i].getDocumento().equals(actualizado.getDocumento())) {
                    return false;
                }
            }
        }

        for (int i = 0; i < cantidad; i++) {

            if (clientes[i] == cliente) {
                clientes[i] = actualizado;
                return true;
            }
        }

        return false;
    }
    
    public boolean eliminarCliente(String documento) {

        for (int i = 0; i < cantidad; i++) {

            if (clientes[i].getDocumento().equals(documento)) {

                clientes[i] = clientes[cantidad - 1];
                clientes[cantidad - 1] = null;
                cantidad--;

                return true;
            }
        }

        return false;
    }
    
        public Cliente[] getClientes() {
        return clientes;
    }

    public int getCantidad() {
        return cantidad;
    }
    
    public void listarClientes() {

        for (int i = 0; i < cantidad; i++) {

            System.out.println("Documento: " + clientes[i].getDocumento());
            System.out.println("Nombres: " + clientes[i].getNombres());
            System.out.println("Teléfono: " + clientes[i].getTelefono());
            System.out.println("Correo: " + clientes[i].getCorreo());
            System.out.println("Dirección: " + clientes[i].getDireccion());

            if (clientes[i] instanceof Minorista) {
                System.out.println("Tipo: Minorista");
            } else if (clientes[i] instanceof Mayorista) {
                System.out.println("Tipo: Mayorista");
            } else if (clientes[i] instanceof Institucional) {
                System.out.println("Tipo: Institucional");
            }

            System.out.println("---------------------------");
        }
    }
    
    
}
