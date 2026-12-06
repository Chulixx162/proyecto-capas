package com.sena.backend.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sena.backend.model.Aprendiz;
import com.sena.backend.model.Calificacion;
import com.sena.backend.model.Curso;
import com.sena.backend.model.Instructor;
import com.sena.backend.model.Matricula;
import com.sena.backend.model.Programa;
import com.sena.backend.repository.AprendizRepository;
import com.sena.backend.repository.CalificacionRepository;
import com.sena.backend.repository.CursoRepository;
import com.sena.backend.repository.InstructorRepository;
import com.sena.backend.repository.MatriculaRepository;
import com.sena.backend.repository.ProgramaRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(
            ProgramaRepository programaRepository,
            AprendizRepository aprendizRepository,
            InstructorRepository instructorRepository,
            CursoRepository cursoRepository,
            MatriculaRepository matriculaRepository,
            CalificacionRepository calificacionRepository) {
        return args -> {
            if (programaRepository.count() == 0) {
                programaRepository.saveAll(List.of(
                        new Programa("Análisis y Desarrollo de Software", "ADSO", "Tecnólogo", 24, true),
                        new Programa("Desarrollo de Sistemas de Información", "DSI", "Técnico", 15, true)
                ));
            }

            if (aprendizRepository.count() == 0) {
                aprendizRepository.saveAll(List.of(
                        new Aprendiz(
                                "1001234567",
                                "Juan David",
                                "Pérez López",
                                "juan.perez@example.com",
                                "3001234567",
                                LocalDate.of(2003, 5, 15),
                                "Neiva",
                                "Activo"
                        ),
                        new Aprendiz(
                                "1002345678",
                                "María Fernanda",
                                "Gómez Ruiz",
                                "maria.gomez@example.com",
                                "3109876543",
                                LocalDate.of(2002, 8, 20),
                                "Pitalito",
                                "Activo"
                        ),
                        new Aprendiz(
                                "1003456789",
                                "Andrés Felipe",
                                "Rodríguez Díaz",
                                "andres.rodriguez@example.com",
                                "3204567890",
                                LocalDate.of(2004, 1, 10),
                                "Neiva",
                                "Inactivo"
                        )
                ));
            }

            if (instructorRepository.count() == 0) {
                instructorRepository.saveAll(List.of(
                        new Instructor(
                                "12345678",
                                "Carlos",
                                "Ramírez",
                                "carlos.ramirez@example.com",
                                "Desarrollo de Software",
                                true
                        ),
                        new Instructor(
                                "87654321",
                                "Laura",
                                "Martínez",
                                "laura.martinez@example.com",
                                "Bases de Datos",
                                true
                        )
                ));
            }

            if (cursoRepository.count() == 0) {
                List<Instructor> instructores = instructorRepository.findAllByOrderByIdAsc();
                if (instructores.size() >= 2) {
                    Instructor inst1 = instructores.get(0);
                    Instructor inst2 = instructores.get(1);
                    cursoRepository.saveAll(List.of(
                            new Curso(
                                    "Fundamentos de Java",
                                    "Introducción a la programación orientada a objetos",
                                    60,
                                    inst1,
                                    "Inactivo"
                            ),
                            new Curso(
                                    "Bases de Datos SQL",
                                    "Diseño y consultas de bases de datos relacionales",
                                    48,
                                    inst2,
                                    "Disponible"
                            ),
                            new Curso(
                                    "Desarrollo Web con React",
                                    "Desarrollo de interfaces web modernas",
                                    60,
                                    inst1,
                                    "Disponible"
                            )
                    ));
                }
            }

            if (matriculaRepository.count() == 0) {
                List<Aprendiz> aprendices = aprendizRepository.findAllByOrderByIdAsc();
                List<Curso> cursos = cursoRepository.findAllByOrderByIdAsc();
                if (aprendices.size() >= 3 && cursos.size() >= 3) {
                    Aprendiz apr1 = aprendices.get(0);
                    Aprendiz apr2 = aprendices.get(1);
                    Aprendiz apr3 = aprendices.get(2);
                    Curso cur1 = cursos.get(0);
                    Curso cur2 = cursos.get(1);
                    Curso cur3 = cursos.get(2);
                    matriculaRepository.saveAll(List.of(
                            new Matricula(apr1, cur1, LocalDate.of(2026, 11, 1), "Matriculado"),
                            new Matricula(apr1, cur2, LocalDate.of(2026, 11, 2), "Matriculado"),
                            new Matricula(apr2, cur1, LocalDate.of(2026, 11, 3), "Matriculado"),
                            new Matricula(apr3, cur3, LocalDate.of(2026, 11, 4), "Retirado")
                    ));
                }
            }

            if (calificacionRepository.count() == 0) {
                List<Matricula> matriculas = matriculaRepository.findAllByOrderByIdAsc();
                if (matriculas.size() >= 3) {
                    calificacionRepository.saveAll(List.of(
                            new Calificacion(matriculas.get(0), 4.5, "Excelente desempeño", LocalDate.of(2026, 11, 15)),
                            new Calificacion(matriculas.get(1), 3.8, "Buen desempeño", LocalDate.of(2026, 11, 16)),
                            new Calificacion(matriculas.get(2), 2.5, "Requiere refuerzo", LocalDate.of(2026, 11, 17))
                    ));
                }
            }
        };
    }
}
