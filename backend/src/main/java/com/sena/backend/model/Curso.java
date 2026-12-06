package com.sena.backend.model;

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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del curso es obligatorio")
    @Size(min = 2, max = 45, message = "El nombre debe tener entre 2 y 45 caracteres")
    @Column(nullable = false, length = 45)
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 2, max = 150, message = "La descripción debe tener entre 2 y 150 caracteres")
    @Column(nullable = false, length = 150)
    private String descripcion;

    @NotNull(message = "Las horas son obligatorias")
    @Min(value = 1, message = "Las horas mínimas son 1")
    @Max(value = 5000, message = "Las horas máximas son 5000")
    @Column(nullable = false)
    private Integer horas;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    @JsonIgnore
    private Instructor instructor;

    @Transient
    @NotNull(message = "El instructor es obligatorio")
    @Positive(message = "El instructor seleccionado no es válido")
    private Long instructorId;

    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 30, message = "El estado no puede superar los 30 caracteres")
    @Column(nullable = false, length = 30)
    private String estado = "Disponible";

    public Curso() {
    }

    public Curso(String nombre, String descripcion, Integer horas, Instructor instructor, String estado) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.horas = horas;
        this.instructor = instructor;
        this.instructorId = instructor != null ? instructor.getId() : null;
        this.estado = estado;
    }

    @PostLoad
    private void syncTransientIds() {
        if (this.instructor != null) {
            this.instructorId = this.instructor.getId();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getHoras() {
        return horas;
    }

    public void setHoras(Integer horas) {
        this.horas = horas;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
        if (instructor != null) {
            this.instructorId = instructor.getId();
        }
    }

    public Long getInstructorId() {
        return instructor != null ? instructor.getId() : instructorId;
    }

    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }

    public String getInstructorNombre() {
        if (instructor == null) {
            return "Sin asignar";
        }
        return (instructor.getNombres() + " " + instructor.getApellidos()).trim();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
