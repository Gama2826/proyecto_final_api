package edu.poo.concesionario.view;

import edu.poo.concesionario.model.Moto;
import edu.poo.concesionario.model.Proveedor;
import edu.poo.concesionario.model.Venta;
import java.util.List;
import java.util.Scanner;

/**
 * Vista de consola: solo muestra información y lee datos del usuario.
 * Es la única clase del proyecto que usa System.out y Scanner.
 */
public class ConsolaView {

    private static final String[] METODOS_PAGO = {"Efectivo", "Transferencia", "Crédito"};
    private static final String[] ESTADOS_TRASPASO = {"Pendiente", "En trámite", "Completado"};

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Muestra el menú principal y lee la opción elegida.
     *
     * @return número de la opción elegida
     */
    public int leerOpcion() {
        System.out.println("""

                ===== CONCESIONARIO DE MOTOS =====
                --- Proveedores ---
                 1. Listar proveedores
                 2. Consultar proveedor por id
                 3. Registrar proveedor
                 4. Reemplazar proveedor
                 5. Eliminar proveedor
                 6. Ver motos de un proveedor
                --- Motos ---
                 7. Listar motos
                 8. Consultar moto por id
                 9. Registrar moto
                10. Reemplazar moto
                11. Eliminar moto
                12. Listar motos por disponibilidad
                --- Ventas ---
                13. Listar ventas
                14. Consultar venta por id
                15. Registrar venta
                16. Reemplazar venta
                17. Eliminar venta
                 0. Salir""");
        return leerEntero("Opción: ");
    }

    /** @return proveedor con los datos escritos por el usuario */
    public Proveedor leerProveedor() {
        return new Proveedor(
                leerTexto("Documento (cédula o NIT): "),
                leerTexto("Nombre completo: "),
                leerTexto("Teléfono: "),
                leerTexto("Correo: "));
    }

    /** @return moto con los datos escritos por el usuario */
    public Moto leerMoto() {
        return new Moto(
                leerTexto("Marca: "),
                leerTexto("Referencia: "),
                leerEntero("Modelo (año entre 1990 y 2027): "),
                leerEntero("Kilometraje: "),
                leerDecimal("Precio de venta (COP): "),
                leerSiNo("¿Está disponible? (s/n): "),
                leerEntero("Id del proveedor: "));
    }

    /** @return venta con los datos escritos por el usuario */
    public Venta leerVenta() {
        double valor = leerDecimal("Valor final (COP): ");
        String metodo = leerDeLista("Método de pago", METODOS_PAGO);
        String estado = leerDeLista("Estado del traspaso", ESTADOS_TRASPASO);
        String observaciones = leerTexto("Observaciones (puede dejarlas vacías): ");
        int motoId = leerEntero("Id de la moto: ");
        return new Venta(valor, metodo, estado, observaciones, motoId);
    }

    /**
     * Pide el identificador de un registro.
     *
     * @param entidad nombre de la entidad, por ejemplo "moto"
     * @return identificador escrito por el usuario
     */
    public int leerId(String entidad) {
        return leerEntero("Id de " + entidad + ": ");
    }

    /** @return true si el usuario quiere ver las motos disponibles, false si las vendidas */
    public boolean leerDisponibilidad() {
        return leerSiNo("¿Ver motos disponibles? (s = disponibles, n = vendidas): ");
    }

    public void mostrarProveedores(List<Proveedor> proveedores) {
        mostrarLista(proveedores, "No hay proveedores registrados.");
    }

    public void mostrarMotos(List<Moto> motos) {
        mostrarLista(motos, "No hay motos para mostrar.");
    }

    public void mostrarVentas(List<Venta> ventas) {
        mostrarLista(ventas, "No hay ventas registradas.");
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje) {
        System.out.println("ERROR: " + mensaje);
    }

    private void mostrarLista(List<?> elementos, String mensajeVacio) {
        if (elementos.isEmpty()) {
            System.out.println(mensajeVacio);
            return;
        }
        elementos.forEach(System.out::println);
    }

    private String leerTexto(String etiqueta) {
        System.out.print(etiqueta);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String etiqueta) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(etiqueta));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero.");
            }
        }
    }

    private double leerDecimal(String etiqueta) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(etiqueta).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido, por ejemplo 25000000.");
            }
        }
    }

    private boolean leerSiNo(String etiqueta) {
        while (true) {
            String respuesta = leerTexto(etiqueta).toLowerCase();
            if (respuesta.equals("s")) {
                return true;
            }
            if (respuesta.equals("n")) {
                return false;
            }
            System.out.println("Responda con s o n.");
        }
    }

    private String leerDeLista(String titulo, String[] opciones) {
        System.out.println(titulo + ":");
        for (int i = 0; i < opciones.length; i++) {
            System.out.println("  " + (i + 1) + ". " + opciones[i]);
        }
        while (true) {
            int eleccion = leerEntero("Elija una opción: ");
            if (eleccion >= 1 && eleccion <= opciones.length) {
                return opciones[eleccion - 1];
            }
            System.out.println("Elija un número entre 1 y " + opciones.length + ".");
        }
    }
}
