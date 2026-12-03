package edu.poo.concesionario.controller;

import edu.poo.concesionario.model.Moto;
import edu.poo.concesionario.model.Proveedor;
import edu.poo.concesionario.model.Venta;
import edu.poo.concesionario.repository.ApiException;
import edu.poo.concesionario.repository.MotoRepository;
import edu.poo.concesionario.repository.ProveedorRepository;
import edu.poo.concesionario.repository.VentaRepository;
import edu.poo.concesionario.view.ConsolaView;

/**
 * Coordina las acciones del usuario, los repositorios y la vista.
 */
public class ConcesionarioController {

    private final ProveedorRepository proveedorRepository;
    private final MotoRepository motoRepository;
    private final VentaRepository ventaRepository;
    private final ConsolaView vista;

    /**
     * @param proveedorRepository acceso a /proveedores
     * @param motoRepository      acceso a /motos
     * @param ventaRepository     acceso a /ventas
     * @param vista               vista de consola
     */
    public ConcesionarioController(ProveedorRepository proveedorRepository,
                                   MotoRepository motoRepository,
                                   VentaRepository ventaRepository,
                                   ConsolaView vista) {
        this.proveedorRepository = proveedorRepository;
        this.motoRepository = motoRepository;
        this.ventaRepository = ventaRepository;
        this.vista = vista;
    }

    /** Ejecuta el menú hasta que el usuario decida salir. */
    public void iniciar() {
        int opcion;
        do {
            opcion = vista.leerOpcion();
            try {
                ejecutar(opcion);
            } catch (ApiException e) {
                vista.mostrarError(e.getMessage());
            }
        } while (opcion != 0);
    }

    private void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> vista.mostrarProveedores(proveedorRepository.listar());
            case 2 -> consultarProveedor();
            case 3 -> registrarProveedor();
            case 4 -> reemplazarProveedor();
            case 5 -> eliminarProveedor();
            case 6 -> vista.mostrarMotos(proveedorRepository.listarMotos(vista.leerId("proveedor")));
            case 7 -> vista.mostrarMotos(motoRepository.listar());
            case 8 -> consultarMoto();
            case 9 -> registrarMoto();
            case 10 -> reemplazarMoto();
            case 11 -> eliminarMoto();
            case 12 -> vista.mostrarMotos(
                    motoRepository.listarPorDisponibilidad(vista.leerDisponibilidad()));
            case 13 -> vista.mostrarVentas(ventaRepository.listar());
            case 14 -> consultarVenta();
            case 15 -> registrarVenta();
            case 16 -> reemplazarVenta();
            case 17 -> eliminarVenta();
            case 0 -> vista.mostrarMensaje("Hasta pronto.");
            default -> vista.mostrarError("Opción no válida.");
        }
    }

    // ------------------------------------------------------------ Proveedores

    private void consultarProveedor() {
        Proveedor proveedor = proveedorRepository.buscarPorId(vista.leerId("proveedor"));
        vista.mostrarMensaje(proveedor.toString());
    }

    private void registrarProveedor() {
        Proveedor creado = proveedorRepository.crear(vista.leerProveedor());
        vista.mostrarMensaje("Proveedor registrado: " + creado);
    }

    private void reemplazarProveedor() {
        int id = vista.leerId("proveedor");
        Proveedor actualizado = proveedorRepository.actualizar(id, vista.leerProveedor());
        vista.mostrarMensaje("Proveedor actualizado: " + actualizado);
    }

    private void eliminarProveedor() {
        proveedorRepository.eliminar(vista.leerId("proveedor"));
        vista.mostrarMensaje("Proveedor eliminado.");
    }

    // ------------------------------------------------------------------ Motos

    private void consultarMoto() {
        Moto moto = motoRepository.buscarPorId(vista.leerId("moto"));
        vista.mostrarMensaje(moto.toString());
    }

    private void registrarMoto() {
        Moto creada = motoRepository.crear(vista.leerMoto());
        vista.mostrarMensaje("Moto registrada: " + creada);
    }

    private void reemplazarMoto() {
        int id = vista.leerId("moto");
        Moto actualizada = motoRepository.actualizar(id, vista.leerMoto());
        vista.mostrarMensaje("Moto actualizada: " + actualizada);
    }

    private void eliminarMoto() {
        motoRepository.eliminar(vista.leerId("moto"));
        vista.mostrarMensaje("Moto eliminada.");
    }

    // ----------------------------------------------------------------- Ventas

    private void consultarVenta() {
        Venta venta = ventaRepository.buscarPorId(vista.leerId("venta"));
        vista.mostrarMensaje(venta.toString());
    }

    private void registrarVenta() {
        Venta creada = ventaRepository.crear(vista.leerVenta());
        vista.mostrarMensaje("Venta registrada: " + creada);
    }

    private void reemplazarVenta() {
        int id = vista.leerId("venta");
        Venta actualizada = ventaRepository.actualizar(id, vista.leerVenta());
        vista.mostrarMensaje("Venta actualizada: " + actualizada);
    }

    private void eliminarVenta() {
        ventaRepository.eliminar(vista.leerId("venta"));
        vista.mostrarMensaje("Venta eliminada. La moto volvió al inventario.");
    }
}
