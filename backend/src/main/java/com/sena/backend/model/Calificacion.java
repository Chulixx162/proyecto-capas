package com.sena.backend.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "calificaciones")
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "matricula_id", nullable = false)
    @JsonIgnore
    private Matricula matricula;

    @Transient
    @NotNull(message = "La matrícula es obligatoria")
    @Positive(message = "La matrícula seleccionada no es válida")
    private Long matriculaId;

    @NotNull(message = "La nota es obligatoria")
    @DecimalMin(value = "0.0", message = "La nota mínima es 0.0")
    @DecimalMax(value = "5.0", message = "La nota máxima es 5.0")
    @Column(nullable = false)
    private Double nota;

    @NotBlank(message = "La observación es obligatoria")
    @Size(min = 2, max = 150, message = "La observación debe tener entre 2 y 150 caracteres")
    @Column(nullable = false, length = 150)
    private String observacion;

    @NotNull(message = "La fecha es obligatoria")
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull(message = "El estado es obligatorio")
    @Column(nullable = false, columnDefinition = "boolean not null default true")
    private Boolean estado = true;

    public Calificacion() {
    }

    public Calificacion(Matricula matricula, Double nota, String observacion, LocalDate fecha) {
        this.matricula = matricula;
        this.matriculaId = matricula != null ? matricula.getId() : null;
        this.nota = nota;
        this.observacion = observacion;
        this.fecha = fecha;
    }

    @PostLoad
    private void syncTransientIds() {
        if (this.matricula != null) {
            this.matriculaId = this.matricula.getId();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Matricula getMatricula() {
        return matricula;
    }

    public void setMatricula(Matricula matricula) {
        this.matricula = matricula;
        if (matricula != null) {
            this.matriculaId = matricula.getId();
        }
    }

    public Long getMatriculaId() {
        return matricula != null ? matricula.getId() : matriculaId;
    }

    public void setMatriculaId(Long matriculaId) {
        this.matriculaId = matriculaId;
    }

    public String getAprendizNombre() {
        return matricula != null ? matricula.getAprendizNombre() : "Desconocido";
    }

    public String getCursoNombre() {
        return matricula != null ? matricula.getCursoNombre() : "Desconocido";
    }

    public String getMatriculaEstado() {
        return matricula != null ? matricula.getEstado() : "";
    }

    public Double getNota() {
        return nota;
    }

    public void setNota(Double nota) {
        this.nota = nota;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}
