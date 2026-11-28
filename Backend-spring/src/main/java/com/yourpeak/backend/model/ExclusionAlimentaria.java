package com.yourpeak.backend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** Alimento que el cliente no consume, por alergia o por preferencia. */
@Entity
@Table(name = "exclusion_alimentaria")
public class ExclusionAlimentaria {

    public static final String ALERGIA = "ALERGIA";
    public static final String PREFERENCIA = "PREFERENCIA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_exclusion")
    private Long idExclusion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "nombre", nullable = false, length = 80)
    private String nombre;

    @Column(name = "tipo", nullable = false, length = 15)
    private String tipo;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    protected ExclusionAlimentaria() {
        // Constructor requerido por JPA.
    }

    public ExclusionAlimentaria(Cliente cliente, String nombre, String tipo) {
        this.cliente = cliente;
        this.nombre = nombre;
        this.tipo = tipo;
        this.fechaRegistro = LocalDateTime.now(ZoneId.of("America/Lima"));
    }

    public Long getIdExclusion() { return idExclusion; }
    public Cliente getCliente() { return cliente; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public boolean esAlergia() { return ALERGIA.equals(tipo); }
}
