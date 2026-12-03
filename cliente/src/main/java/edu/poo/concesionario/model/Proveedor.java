package edu.poo.concesionario.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa a un proveedor tal como lo expone la API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Proveedor {

    private Integer id;
    private String documento;
    @JsonProperty("nombre_completo")
    private String nombreCompleto;
    private String telefono;
    private String correo;

    /** Constructor vacío requerido por Jackson. */
    public Proveedor() {
    }

    /**
     * Crea un proveedor que aún no está registrado en la API.
     *
     * @param documento      cédula o NIT del proveedor
     * @param nombreCompleto nombre completo del proveedor
     * @param telefono       número de contacto
     * @param correo         correo electrónico de contacto
     */
    public Proveedor(String documento, String nombreCompleto, String telefono, String correo) {
        this.documento = documento;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.correo = correo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return "[%d] %s - doc. %s - tel. %s - %s"
                .formatted(id, nombreCompleto, documento, telefono, correo);
    }
}
