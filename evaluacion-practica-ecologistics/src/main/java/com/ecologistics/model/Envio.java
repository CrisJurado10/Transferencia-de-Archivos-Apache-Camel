package com.ecologistics.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Modelo de Envío")
public class Envio {

    @JsonProperty("id")
    @Schema(description = "ID único del envío", example = "001")
    private String id;

    @JsonProperty("cliente")
    @Schema(description = "Nombre del cliente", example = "Juan Pérez")
    private String cliente;

    @JsonProperty("direccion")
    @Schema(description = "Dirección de entrega", example = "Calle 12 #45")
    private String direccion;

    @JsonProperty("estado")
    @Schema(description = "Estado del envío", example = "Entregado")
    private String estado;

    public Envio() {
    }

    public Envio(String id, String cliente, String direccion, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.direccion = direccion;
        this.estado = estado;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Envio{" +
                "id='" + id + '\'' +
                ", cliente='" + cliente + '\'' +
                ", direccion='" + direccion + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}
