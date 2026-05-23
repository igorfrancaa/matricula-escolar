package com.escola.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "matriculas")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String curso;

    @Column(nullable = false, length = 50)
    private String turno; // MATUTINO, VESPERTINO, NOTURNO

    @Column(nullable = false, length = 10)
    private String serie; // 1º ANO, 2º ANO, etc.

    @Column(nullable = false)
    private LocalDate dataMatricula;

    @Column(nullable = false, length = 20)
    private String status; // ATIVA, CANCELADA, TRANCADA, CONCLUIDA

    @Column(length = 255)
    private String observacoes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    public Matricula() {}

    public Matricula(String codigo, String curso, String turno, String serie,
                     LocalDate dataMatricula, String status, Aluno aluno) {
        this.codigo = codigo;
        this.curso = curso;
        this.turno = turno;
        this.serie = serie;
        this.dataMatricula = dataMatricula;
        this.status = status;
        this.aluno = aluno;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }

    public String getTurno() { return turno; }
    public void setTurno(String turno) { this.turno = turno; }

    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }

    public LocalDate getDataMatricula() { return dataMatricula; }
    public void setDataMatricula(LocalDate dataMatricula) { this.dataMatricula = dataMatricula; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }

    @Override
    public String toString() {
        return String.format(
            "┌─────────────────────────────────────────\n" +
            "│ Matrícula: %-15s  ID: %d\n" +
            "│ Aluno: %s\n" +
            "│ Curso: %s  |  Série: %s\n" +
            "│ Turno: %s  |  Status: %s\n" +
            "│ Data: %s\n" +
            "│ Obs: %s\n" +
            "└─────────────────────────────────────────",
            codigo, id,
            aluno != null ? aluno.getNome() : "N/A",
            curso, serie,
            turno, status,
            dataMatricula,
            observacoes != null ? observacoes : "-"
        );
    }
}
