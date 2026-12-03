package edu.poo.concesionario.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa a una venta tal como la expone la API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Venta {

    private Integer id;
    @JsonProperty("valor_final")
    private double valorFinal;
    @JsonProperty("metodo_pago")
    private String metodoPago;
    @JsonProperty("estado_traspaso")
    private String estadoTraspaso;
    private String observaciones;
    @JsonProperty("moto_id")
    private int motoId;

    /** Constructor vacío requerido por Jackson. */
    public Venta() {
    }

    /**
     * Crea una venta que aún no está registrada en la API.
     *
     * @param valorFinal     monto acordado en COP
     * @param metodoPago     Efectivo, Transferencia o Crédito
     * @param estadoTraspaso Pendiente, En trámite o Completado
     * @param observaciones  notas de entrega o condiciones comerciales
     * @param motoId         identificador de la moto vendida
     */
    public Venta(double valorFinal, String metodoPago, String estadoTraspaso,
                 String observaciones, int motoId) {
        this.valorFinal = valorFinal;
        this.metodoPago = metodoPago;
        this.estadoTraspaso = estadoTraspaso;
        this.observaciones = observaciones;
        this.motoId = motoId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public double getValorFinal() {
        return valorFinal;
    }

    public void setValorFinal(double valorFinal) {
        this.valorFinal = valorFinal;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstadoTraspaso() {
        return estadoTraspaso;
    }

    public void setEstadoTraspaso(String estadoTraspaso) {
        this.estadoTraspaso = estadoTraspaso;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public int getMotoId() {
        return motoId;
    }

    public void setMotoId(int motoId) {
        this.motoId = motoId;
    }

    @Override
    public String toString() {
        return "[%d] moto %d - $%,.0f COP - %s - traspaso: %s - %s"
                .formatted(id, motoId, valorFinal, metodoPago, estadoTraspaso,
                        observaciones == null || observaciones.isBlank()
                                ? "sin observaciones" : observaciones);
    }
}
