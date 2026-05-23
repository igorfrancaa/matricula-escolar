package com.escola.dao;

import com.escola.model.Aluno;
import com.escola.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * DAO para operações CRUD da entidade Aluno.
 */
public class AlunoDAO {

    public Aluno salvar(Aluno aluno) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (aluno.getId() == null) {
                em.persist(aluno);
            } else {
                aluno = em.merge(aluno);
            }
            em.getTransaction().commit();
            return aluno;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erro ao salvar aluno: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public Optional<Aluno> buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Aluno aluno = em.find(Aluno.class, id);
            return Optional.ofNullable(aluno);
        } finally {
            em.close();
        }
    }

    public Optional<Aluno> buscarPorCpf(String cpf) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Aluno> query = em.createQuery(
                "SELECT a FROM Aluno a WHERE a.cpf = :cpf", Aluno.class);
            query.setParameter("cpf", cpf);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public List<Aluno> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT a FROM Aluno a ORDER BY a.nome", Aluno.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Aluno> buscarPorNome(String nome) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Aluno> query = em.createQuery(
                "SELECT a FROM Aluno a WHERE LOWER(a.nome) LIKE LOWER(:nome) ORDER BY a.nome",
                Aluno.class);
            query.setParameter("nome", "%" + nome + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public void deletar(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Aluno aluno = em.find(Aluno.class, id);
            if (aluno == null) {
                throw new RuntimeException("Aluno não encontrado com ID: " + id);
            }
            em.remove(aluno);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erro ao deletar aluno: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public boolean existePorEmail(String email) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                "SELECT COUNT(a) FROM Aluno a WHERE a.email = :email", Long.class)
                .setParameter("email", email)
                .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    public boolean existePorCpf(String cpf) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                "SELECT COUNT(a) FROM Aluno a WHERE a.cpf = :cpf", Long.class)
                .setParameter("cpf", cpf)
                .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}
