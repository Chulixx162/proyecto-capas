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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "matriculas")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "aprendiz_id", nullable = false)
    @JsonIgnore
    private Aprendiz aprendiz;

    @Transient
    @NotNull(message = "El aprendiz es obligatorio")
    @Positive(message = "El aprendiz seleccionado no es válido")
    private Long aprendizId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    @JsonIgnore
    private Curso curso;

    @Transient
    @NotNull(message = "El curso es obligatorio")
    @Positive(message = "El curso seleccionado no es válido")
    private Long cursoId;

    @NotNull(message = "La fecha de matrícula es obligatoria")
    @Column(name = "fecha_matricula", nullable = false)
    private LocalDate fechaMatricula;

    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 30, message = "El estado no puede superar los 30 caracteres")
    @Column(nullable = false, length = 30)
    private String estado = "Matriculado";

    public Matricula() {
    }

    public Matricula(Aprendiz aprendiz, Curso curso, LocalDate fechaMatricula, String estado) {
        this.aprendiz = aprendiz;
        this.aprendizId = aprendiz != null ? aprendiz.getId() : null;
        this.curso = curso;
        this.cursoId = curso != null ? curso.getId() : null;
        this.fechaMatricula = fechaMatricula;
        this.estado = estado;
    }

    @PostLoad
    private void syncTransientIds() {
        if (this.aprendiz != null) {
            this.aprendizId = this.aprendiz.getId();
        }
        if (this.curso != null) {
            this.cursoId = this.curso.getId();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Aprendiz getAprendiz() {
        return aprendiz;
    }

    public void setAprendiz(Aprendiz aprendiz) {
        this.aprendiz = aprendiz;
        if (aprendiz != null) {
            this.aprendizId = aprendiz.getId();
        }
    }

    public Long getAprendizId() {
        return aprendiz != null ? aprendiz.getId() : aprendizId;
    }

    public void setAprendizId(Long aprendizId) {
        this.aprendizId = aprendizId;
    }

    public String getAprendizNombre() {
        if (aprendiz == null) {
            return "Aprendiz #" + aprendizId;
        }
        return (aprendiz.getNombres() + " " + aprendiz.getApellidos()).trim();
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
        if (curso != null) {
            this.cursoId = curso.getId();
        }
    }

    public Long getCursoId() {
        return curso != null ? curso.getId() : cursoId;
    }

    public void setCursoId(Long cursoId) {
        this.cursoId = cursoId;
    }

    public String getCursoNombre() {
        return curso != null ? curso.getNombre() : "Curso #" + cursoId;
    }

    public LocalDate getFechaMatricula() {
        return fechaMatricula;
    }

    public void setFechaMatricula(LocalDate fechaMatricula) {
        this.fechaMatricula = fechaMatricula;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
