package edu.poo.concesionario.repository;

import edu.poo.concesionario.model.Moto;
import java.util.List;

/**
 * Acceso al recurso /motos de la API.
 */
public class MotoRepository extends ApiCrudRepository<Moto> {

    public MotoRepository(ApiClient apiClient) {
        super(apiClient, "/motos", Moto.class);
    }

    /**
     * Consume el endpoint adicional con filtro GET /motos?disponible=true.
     *
     * @param disponible true para las motos en vitrina, false para las vendidas
     * @return motos que cumplen el filtro
     */
    public List<Moto> listarPorDisponibilidad(boolean disponible) {
        return apiClient.obtenerLista(
                recurso + "?disponible=" + disponible + "&limit=" + LIMITE_LISTADO, Moto.class);
    }
}
