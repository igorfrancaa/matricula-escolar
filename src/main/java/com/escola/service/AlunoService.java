package com.escola.service;

import com.escola.dao.AlunoDAO;
import com.escola.model.Aluno;
import com.escola.util.ViaCepClient;
import com.escola.util.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Camada de serviço para Aluno.
 * Aplica regras de negócio e validações antes de acionar o DAO.
 */
public class AlunoService {

    private final AlunoDAO alunoDAO = new AlunoDAO();

    /**
     * Cadastra um novo aluno, buscando endereço via ViaCEP.
     */
    public Aluno cadastrar(String nome, String cpf, String cep,
                           LocalDate dataNascimento, String email, String telefone) {

        Validator.naoVazio(nome, "Nome");
        Validator.naoVazio(cpf, "CPF");
        Validator.naoVazio(cep, "CEP");
        Validator.naoVazio(email, "E-mail");

        String cpfLimpo = Validator.limparCpf(cpf);
        if (!Validator.isCpfValido(cpfLimpo)) {
            throw new IllegalArgumentException("CPF inválido: " + cpf);
        }
        if (alunoDAO.existePorCpf(cpfLimpo)) {
            throw new IllegalArgumentException("Já existe um aluno cadastrado com este CPF.");
        }
        if (!Validator.isEmailValido(email)) {
            throw new IllegalArgumentException("E-mail inválido: " + email);
        }
        if (alunoDAO.existePorEmail(email)) {
            throw new IllegalArgumentException("Já existe um aluno cadastrado com este e-mail.");
        }
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento inválida.");
        }

        // Consome API ViaCEP
        System.out.println("  🌐 Consultando endereço na API ViaCEP...");
        ViaCepClient.EnderecoDTO endereco = ViaCepClient.buscarCep(cep);
        System.out.println("  ✅ Endereço encontrado: " + endereco);

        Aluno aluno = new Aluno(nome.trim(), cpfLimpo, endereco.cep, dataNascimento, email.trim().toLowerCase(), telefone);
        aluno.setLogradouro(endereco.logradouro);
        aluno.setBairro(endereco.bairro);
        aluno.setCidade(endereco.cidade);
        aluno.setUf(endereco.uf);

        return alunoDAO.salvar(aluno);
    }

    /**
     * Atualiza dados do aluno. Se o CEP mudar, consulta ViaCEP novamente.
     */
    public Aluno atualizar(Long id, String nome, String cep, String email, String telefone) {
        Aluno aluno = alunoDAO.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado com ID: " + id));

        if (nome != null && !nome.isBlank()) {
            aluno.setNome(nome.trim());
        }
        if (email != null && !email.isBlank()) {
            if (!Validator.isEmailValido(email)) {
                throw new IllegalArgumentException("E-mail inválido: " + email);
            }
            aluno.setEmail(email.trim().toLowerCase());
        }
        if (telefone != null && !telefone.isBlank()) {
            aluno.setTelefone(telefone.trim());
        }
        if (cep != null && !cep.isBlank() && !Validator.limparCep(cep).equals(aluno.getCep())) {
            System.out.println("  🌐 CEP alterado — consultando ViaCEP...");
            ViaCepClient.EnderecoDTO endereco = ViaCepClient.buscarCep(cep);
            System.out.println("  ✅ Endereço: " + endereco);
            aluno.setCep(endereco.cep);
            aluno.setLogradouro(endereco.logradouro);
            aluno.setBairro(endereco.bairro);
            aluno.setCidade(endereco.cidade);
            aluno.setUf(endereco.uf);
        }

        return alunoDAO.salvar(aluno);
    }

    public List<Aluno> listarTodos() {
        return alunoDAO.listarTodos();
    }

    public Optional<Aluno> buscarPorId(Long id) {
        return alunoDAO.buscarPorId(id);
    }

    public List<Aluno> buscarPorNome(String nome) {
        return alunoDAO.buscarPorNome(nome);
    }

    public void deletar(Long id) {
        alunoDAO.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado com ID: " + id));
        alunoDAO.deletar(id);
    }

    /** Consulta CEP avulso (sem cadastrar aluno). */
    public ViaCepClient.EnderecoDTO consultarCep(String cep) {
        return ViaCepClient.buscarCep(cep);
    }
}
