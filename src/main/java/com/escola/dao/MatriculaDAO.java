package com.escola.dao;

import com.escola.model.Matricula;
import com.escola.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * DAO para operações CRUD da entidade Matricula.
 */
public class MatriculaDAO {

    public Matricula salvar(Matricula matricula) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (matricula.getId() == null) {
                em.persist(matricula);
            } else {
                matricula = em.merge(matricula);
            }
            em.getTransaction().commit();
            return matricula;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erro ao salvar matrícula: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public Optional<Matricula> buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Matricula> query = em.createQuery(
                "SELECT m FROM Matricula m JOIN FETCH m.aluno WHERE m.id = :id", Matricula.class);
            query.setParameter("id", id);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public Optional<Matricula> buscarPorCodigo(String codigo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Matricula> query = em.createQuery(
                "SELECT m FROM Matricula m JOIN FETCH m.aluno WHERE m.codigo = :codigo", Matricula.class);
            query.setParameter("codigo", codigo);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public List<Matricula> listarTodas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT m FROM Matricula m JOIN FETCH m.aluno ORDER BY m.dataMatricula DESC",
                Matricula.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Matricula> listarPorAluno(Long alunoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Matricula> query = em.createQuery(
                "SELECT m FROM Matricula m JOIN FETCH m.aluno WHERE m.aluno.id = :alunoId ORDER BY m.dataMatricula DESC",
                Matricula.class);
            query.setParameter("alunoId", alunoId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Matricula> listarPorStatus(String status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Matricula> query = em.createQuery(
                "SELECT m FROM Matricula m JOIN FETCH m.aluno WHERE m.status = :status ORDER BY m.dataMatricula DESC",
                Matricula.class);
            query.setParameter("status", status.toUpperCase());
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public void deletar(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Matricula m = em.find(Matricula.class, id);
            if (m == null) throw new RuntimeException("Matrícula não encontrada com ID: " + id);
            em.remove(m);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erro ao deletar matrícula: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public boolean existePorCodigo(String codigo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                "SELECT COUNT(m) FROM Matricula m WHERE m.codigo = :codigo", Long.class)
                .setParameter("codigo", codigo)
                .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    /** Gera próximo código sequencial no formato MAT-YYYYMMDD-XXXX */
    public String gerarProximoCodigo() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(m) FROM Matricula m", Long.class)
                           .getSingleResult();
            String data = java.time.LocalDate.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
            return String.format("MAT-%s-%04d", data, count + 1);
        } finally {
            em.close();
        }
    }
}
