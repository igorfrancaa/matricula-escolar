package com.escola.service;

import com.escola.dao.AlunoDAO;
import com.escola.dao.MatriculaDAO;
import com.escola.model.Aluno;
import com.escola.model.Matricula;
import com.escola.util.Validator;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Camada de serviço para Matricula.
 */
public class MatriculaService {

    private final MatriculaDAO matriculaDAO = new MatriculaDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();

    public static final List<String> TURNOS  = Arrays.asList("MATUTINO", "VESPERTINO", "NOTURNO");
    public static final List<String> STATUS  = Arrays.asList("ATIVA", "CANCELADA", "TRANCADA", "CONCLUIDA");

    public Matricula criar(Long alunoId, String curso, String turno, String serie, String observacoes) {
        Validator.naoVazio(curso, "Curso");
        Validator.naoVazio(turno, "Turno");
        Validator.naoVazio(serie, "Série");

        if (!TURNOS.contains(turno.toUpperCase())) {
            throw new IllegalArgumentException("Turno inválido. Opções: " + TURNOS);
        }

        Aluno aluno = alunoDAO.buscarPorId(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado com ID: " + alunoId));

        String codigo = matriculaDAO.gerarProximoCodigo();

        Matricula matricula = new Matricula(
            codigo, curso.trim(), turno.toUpperCase(), serie.trim(),
            LocalDate.now(), "ATIVA", aluno
        );
        matricula.setObservacoes(observacoes);

        return matriculaDAO.salvar(matricula);
    }

    public Matricula atualizarStatus(Long id, String novoStatus) {
        if (!STATUS.contains(novoStatus.toUpperCase())) {
            throw new IllegalArgumentException("Status inválido. Opções: " + STATUS);
        }
        Matricula m = matriculaDAO.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Matrícula não encontrada com ID: " + id));
        m.setStatus(novoStatus.toUpperCase());
        return matriculaDAO.salvar(m);
    }

    public Matricula atualizar(Long id, String curso, String turno, String serie, String observacoes) {
        Matricula m = matriculaDAO.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Matrícula não encontrada com ID: " + id));

        if (curso != null && !curso.isBlank())  m.setCurso(curso.trim());
        if (serie != null && !serie.isBlank())  m.setSerie(serie.trim());
        if (turno != null && !turno.isBlank()) {
            if (!TURNOS.contains(turno.toUpperCase())) {
                throw new IllegalArgumentException("Turno inválido. Opções: " + TURNOS);
            }
            m.setTurno(turno.toUpperCase());
        }
        if (observacoes != null) m.setObservacoes(observacoes.trim());

        return matriculaDAO.salvar(m);
    }

    public List<Matricula> listarTodas() {
        return matriculaDAO.listarTodas();
    }

    public List<Matricula> listarPorAluno(Long alunoId) {
        return matriculaDAO.listarPorAluno(alunoId);
    }

    public List<Matricula> listarPorStatus(String status) {
        return matriculaDAO.listarPorStatus(status);
    }

    public Optional<Matricula> buscarPorId(Long id) {
        return matriculaDAO.buscarPorId(id);
    }

    public void deletar(Long id) {
        matriculaDAO.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Matrícula não encontrada com ID: " + id));
        matriculaDAO.deletar(id);
    }
}
