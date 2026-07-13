package com.empresa.guias.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "guias_despacho_v2") // Tabla distinta a semanas anteriores
public class GuiaDespacho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transportista;
    private LocalDate fecha;
    private String estado;
    private String s3Url;

    // Constructores
    public GuiaDespacho() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTransportista() { return transportista; }
    public void setTransportista(String transportista) { this.transportista = transportista; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getS3Url() { return s3Url; }
    public void setS3Url(String s3Url) { this.s3Url = s3Url; }
}