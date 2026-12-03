package edu.poo.concesionario.repository;

import edu.poo.concesionario.model.Venta;

/**
 * Acceso al recurso /ventas de la API.
 */
public class VentaRepository extends ApiCrudRepository<Venta> {

    public VentaRepository(ApiClient apiClient) {
        super(apiClient, "/ventas", Venta.class);
    }
}
