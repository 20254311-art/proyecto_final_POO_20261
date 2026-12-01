/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases.gestion;

/**
 *
 * @author Aldo
 */

import clases.Cliente;
import clases.DetallePedido;
import clases.Pedido;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.Locale;
import clases.Tela;
import clases.Insumo;

public class GestionPedidos {

    protected Pedido[] pedidos;
    protected int cantidad;
    protected int siguienteNumero;

    public GestionPedidos() {
        pedidos = new Pedido[100];
        cantidad = 0;
        siguienteNumero = 1;
    }

    // REGISTRAR PEDIDO
    public String registrarPedido(
        Cliente cliente,
        LocalDate fechaEntrega,
        DetallePedido[] detalles,
        int cantidadDetalles,
        GestionTelas gestionTelas,
        GestionInsumos gestionInsumos,
        String[] codigosInsumos,
        int[] cantidadesInsumos,
        int cantidadInsumos,
        int prendasPorDia,
        int pedidosComprometidos) {

        // VALIDAR CAPACIDAD DEL ARREGLO
        if (cantidad >= pedidos.length) {
            return "No hay espacio para registrar más pedidos.";
        }

        // VALIDAR CLIENTE
        if (cliente == null) {
            return "Debe seleccionar un cliente.";
        }

        // VALIDAR FECHA
        if (fechaEntrega == null) {
            return "Debe ingresar una fecha de entrega.";
        }

        if (fechaEntrega.isBefore(LocalDate.now().plusDays(7))) {
            return "La entrega debe ser como mínimo dentro de siete días.";
        }

        // VALIDAR DETALLES
        if (detalles == null || cantidadDetalles <= 0
                || cantidadDetalles > detalles.length) {
            return "Debe ingresar los detalles del pedido.";
        }

        int totalPrendas = 0;

        for (int i = 0; i < cantidadDetalles; i++) {

            if (detalles[i] == null ||
                    detalles[i].getPrenda() == null) {
                return "Existe un detalle de pedido vacío.";
            }

            if (detalles[i].getCantidad() <= 0) {
                return "La cantidad debe ser mayor que cero.";
            }

            if (detalles[i].getColor() == null ||
                    detalles[i].getColor().trim().isEmpty()) {
                return "Debe ingresar el color de cada modelo.";
            }

            String talla = detalles[i].getTalla();

            if (talla == null ||
                    !(talla.equals("S") || talla.equals("M")
                    || talla.equals("L") || talla.equals("XL"))) {
                return "La talla debe ser S, M, L o XL.";
            }

            if (!detalles[i].getPrenda().getEstado()
                    .equalsIgnoreCase("Activo")) {
                return "No se puede pedir un modelo descontinuado.";
            }

            totalPrendas += detalles[i].getCantidad();
        }

        // VALIDAR MINIMO DE 50 PRENDAS
        if (totalPrendas < 50) {
            return "El pedido debe tener como mínimo 50 prendas.";
        }

        // VALIDAR STOCK DE TELAS 
          
        String resultadoTelas = validarStockTelas(
        detalles,
        cantidadDetalles,
        gestionTelas
        );

        if (resultadoTelas != null) {
        return resultadoTelas;
 }
        // VALIDAR STOCK DE INSUMOS
    
       String resultadoInsumos = validarStockInsumos(
        codigosInsumos,
        cantidadesInsumos,
        cantidadInsumos,
        gestionInsumos
        );

        if (resultadoInsumos != null) {
           return resultadoInsumos;
}
        // VALIDAR CAPACIDAD DE PRODUCCION
        if (prendasPorDia <= 0 || pedidosComprometidos < 0) {
            return "Los datos de capacidad de producción son incorrectos.";
        }

        int diasHabiles = calcularDiasHabiles(
                LocalDate.now(), fechaEntrega);

        int capacidadTotal = prendasPorDia * diasHabiles;

        int capacidadDisponible =
                capacidadTotal - pedidosComprometidos;

        if (capacidadDisponible < totalPrendas) {
            return "La capacidad de producción no permite "
                    + "cumplir con la fecha solicitada.";
        }

        // REGISTRAR PEDIDO
        Pedido nuevo = new Pedido(
                siguienteNumero,
                LocalDate.now(),
                fechaEntrega,
                cliente,
                detalles,
                cantidadDetalles
        );

        // NOTA: el descuento de tela e insumos se hace en RF06 (al pasar a "En Corte")

       //GUARDAR PEDIDO
         pedidos[cantidad] = nuevo;

         cantidad++;
         siguienteNumero++;

         return "Pedido registrado correctamente.";
    }

    // CALCULAR DIAS HABILES
        public int calcularDiasHabiles(
            LocalDate fechaInicio, LocalDate fechaFin) {

        int dias = 0;

        LocalDate fecha = fechaInicio.plusDays(1);

        while (!fecha.isAfter(fechaFin)) {

            DayOfWeek dia = fecha.getDayOfWeek();

            if (dia != DayOfWeek.SATURDAY
                    && dia != DayOfWeek.SUNDAY) {
                dias++;
            }

            fecha = fecha.plusDays(1);
        }

        return dias;
    }

      // BUSCAR PEDIDO
      public Pedido buscarPedido(int numeroPedido) {
 
        for (int i = 0; i < cantidad; i++) {

            if (pedidos[i].getNumeroPedido() == numeroPedido) {
                return pedidos[i];
            }
        }

        return null;
    }

    // OBTENER PEDIDOS
    public Pedido[] getPedidos() {
        return pedidos;
    }

    // OBTENER CANTIDAD
    public int getCantidad() {
        return cantidad;
    }
    
    

    
    // VALIDAR STOCK DE TELAS (por tipo y color)
    // calcularConsumoTela() ya incluye el 5% de merma, no se vuelve a multiplicar
    public String validarStockTelas(
            DetallePedido[] detalles,
            int cantidadDetalles,
            GestionTelas gestionTelas) {

        Tela[] telas = gestionTelas.getTelas();
        int cantidadTelas = gestionTelas.getCantidad();

        for (int i = 0; i < cantidadDetalles; i++) {

            String tipo = detalles[i].getPrenda().getTelaPrincipal();
            String color = detalles[i].getColor();

            boolean yaRevisada = false;

            for (int k = 0; k < i; k++) {
                if (detalles[k].getPrenda().getTelaPrincipal()
                        .equalsIgnoreCase(tipo)
                        && detalles[k].getColor().equalsIgnoreCase(color)) {
                    yaRevisada = true;
                    break;
                }
            }

            if (yaRevisada) {
                continue;
            }

            double consumoTotal = 0;
            double stockTotal = 0;

            for (int j = 0; j < cantidadDetalles; j++) {
                if (detalles[j].getPrenda().getTelaPrincipal()
                        .equalsIgnoreCase(tipo)
                        && detalles[j].getColor().equalsIgnoreCase(color)) {
                    consumoTotal += detalles[j].calcularConsumoTela();
                }
            }

            for (int j = 0; j < cantidadTelas; j++) {
                if (telas[j].getTipo().equalsIgnoreCase(tipo)
                        && telas[j].getColor().equalsIgnoreCase(color)) {
                    stockTotal += telas[j].getMetrosStock();
                }
            }

            if (stockTotal < consumoTotal) {
                return String.format(Locale.US,
                        "Faltan %.1f m de %s color %s.",
                        consumoTotal - stockTotal, tipo, color);
            }
        }

        return null;
    }

    // DESCONTAR STOCK DE TELAS (se usará en RF06, al pasar a "En Corte")
    public void descontarStockTelas(
            DetallePedido[] detalles,
            int cantidadDetalles,
            GestionTelas gestionTelas) {

        Tela[] telas = gestionTelas.getTelas();
        int cantidadTelas = gestionTelas.getCantidad();

        for (int i = 0; i < cantidadDetalles; i++) {

            String tipo = detalles[i].getPrenda().getTelaPrincipal();
            String color = detalles[i].getColor();

            double consumo = detalles[i].calcularConsumoTela();

            for (int j = 0; j < cantidadTelas && consumo > 0; j++) {

                if (telas[j].getTipo().equalsIgnoreCase(tipo)
                        && telas[j].getColor().equalsIgnoreCase(color)) {

                    double disponible = telas[j].getMetrosStock();
                    double descuento = Math.min(disponible, consumo);

                    telas[j].setMetrosStock(disponible - descuento);
                    consumo -= descuento;
                }
            }
        }
    }

    // VALIDAR STOCK DE INSUMOS
    public String validarStockInsumos(
            String[] codigos,
            int[] cantidadesNecesarias,
            int cantidadInsumos,
            GestionInsumos gestionInsumos) {

        Insumo[] insumos = gestionInsumos.getInsumos();
        int totalInsumos = gestionInsumos.getCantidad();

        for (int i = 0; i < cantidadInsumos; i++) {

            boolean revisado = false;

            for (int k = 0; k < i; k++) {
                if (codigos[i].equalsIgnoreCase(codigos[k])) {
                    revisado = true;
                    break;
                }
            }

            if (revisado) {
                continue;
            }

            int requerido = 0;
            Insumo encontrado = null;

            for (int j = 0; j < cantidadInsumos; j++) {
                if (codigos[i].equalsIgnoreCase(codigos[j])) {
                    requerido += cantidadesNecesarias[j];
                }
            }

            for (int j = 0; j < totalInsumos; j++) {
                if (insumos[j].getCodigo().equalsIgnoreCase(codigos[i])) {
                    encontrado = insumos[j];
                    break;
                }
            }

            if (encontrado == null) {
                return "No existe el insumo con código " + codigos[i];
            }

            if (encontrado.getStock() < requerido) {
                return "Stock insuficiente de "
                        + encontrado.getNombre()
                        + ". Faltan "
                        + (requerido - encontrado.getStock())
                        + " unidades.";
            }
        }

        return null;
    }

    // DESCONTAR STOCK DE INSUMOS
    public void descontarStockInsumos(
            String[] codigos,
            int[] cantidadesNecesarias,
            int cantidadInsumos,
            GestionInsumos gestionInsumos) {

        Insumo[] insumos = gestionInsumos.getInsumos();
        int totalInsumos = gestionInsumos.getCantidad();

        for (int i = 0; i < cantidadInsumos; i++) {

            boolean revisado = false;

            for (int k = 0; k < i; k++) {
                if (codigos[i].equalsIgnoreCase(codigos[k])) {
                    revisado = true;
                    break;
                }
            }

            if (revisado) {
                continue;
            }

            int requerido = 0;

            for (int j = 0; j < cantidadInsumos; j++) {
                if (codigos[i].equalsIgnoreCase(codigos[j])) {
                    requerido += cantidadesNecesarias[j];
                }
            }

            for (int j = 0; j < totalInsumos; j++) {
                if (insumos[j].getCodigo().equalsIgnoreCase(codigos[i])) {

                    insumos[j].setStock(
                            insumos[j].getStock() - requerido);

                    break;
                }
            }
        }
    }
}


