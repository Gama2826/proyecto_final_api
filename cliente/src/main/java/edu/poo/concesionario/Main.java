package edu.poo.concesionario;

import edu.poo.concesionario.controller.ConcesionarioController;
import edu.poo.concesionario.repository.ApiClient;
import edu.poo.concesionario.repository.MotoRepository;
import edu.poo.concesionario.repository.ProveedorRepository;
import edu.poo.concesionario.repository.VentaRepository;
import edu.poo.concesionario.view.ConsolaView;

/**
 * Punto de entrada: crea los objetos y conecta sus dependencias.
 */
public class Main {

    private static final String URL_API = "http://127.0.0.1:8000";

    /**
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        ApiClient apiClient = new ApiClient(URL_API);
        ConcesionarioController controlador = new ConcesionarioController(
                new ProveedorRepository(apiClient),
                new MotoRepository(apiClient),
                new VentaRepository(apiClient),
                new ConsolaView());
        controlador.iniciar();
    }
}
