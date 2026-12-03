package edu.poo.concesionario.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa a una moto tal como la expone la API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Moto {

    private Integer id;
    private String marca;
    private String referencia;
    private int modelo;
    private int kilometraje;
    @JsonProperty("precio_venta")
    private double precioVenta;
    private boolean disponible = true;
    @JsonProperty("proveedor_id")
    private int proveedorId;

    /** Constructor vacío requerido por Jackson. */
    public Moto() {
    }

    /**
     * Crea una moto que aún no está registrada en la API.
     *
     * @param marca       marca de la moto
     * @param referencia  referencia o línea de la moto
     * @param modelo      año del modelo, entre 1990 y 2027
     * @param kilometraje kilómetros recorridos
     * @param precioVenta precio comercial en COP
     * @param disponible  true si está en vitrina, false si ya fue vendida
     * @param proveedorId identificador del proveedor que la ingresó
     */
    public Moto(String marca, String referencia, int modelo, int kilometraje,
                double precioVenta, boolean disponible, int proveedorId) {
        this.marca = marca;
        this.referencia = referencia;
        this.modelo = modelo;
        this.kilometraje = kilometraje;
        this.precioVenta = precioVenta;
        this.disponible = disponible;
        this.proveedorId = proveedorId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public int getModelo() {
        return modelo;
    }

    public void setModelo(int modelo) {
        this.modelo = modelo;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        this.kilometraje = kilometraje;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public int getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(int proveedorId) {
        this.proveedorId = proveedorId;
    }

    @Override
    public String toString() {
        String estado = disponible ? "disponible" : "vendida";
        return "[%d] %s %s %d - %,d km - $%,.0f COP - proveedor %d - %s"
                .formatted(id, marca, referencia, modelo, kilometraje,
                        precioVenta, proveedorId, estado);
    }
}
