package edu.poo.concesionario.repository;

import edu.poo.concesionario.model.Moto;
import edu.poo.concesionario.model.Proveedor;
import java.util.List;

/**
 * Acceso al recurso /proveedores de la API.
 */
public class ProveedorRepository extends ApiCrudRepository<Proveedor> {

    public ProveedorRepository(ApiClient apiClient) {
        super(apiClient, "/proveedores", Proveedor.class);
    }

    /**
     * Consume el endpoint adicional de relación GET /proveedores/{id}/motos.
     *
     * @param proveedorId identificador del proveedor
     * @return motos registradas a nombre del proveedor
     */
    public List<Moto> listarMotos(int proveedorId) {
        return apiClient.obtenerLista(recurso + "/" + proveedorId + "/motos", Moto.class);
    }
}
