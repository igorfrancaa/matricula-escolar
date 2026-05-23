package com.escola.menu;

import com.escola.model.Aluno;
import com.escola.service.AlunoService;
import com.escola.util.ViaCepClient;
import com.escola.util.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Menu interativo para operações CRUD de Alunos.
 */
public class MenuAluno {

    private final AlunoService alunoService = new AlunoService();
    private final Scanner sc;

    public MenuAluno(Scanner sc) {
        this.sc = sc;
    }

    public void exibir() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n╔══════════════════════════════════╗");
            System.out.println("║         GESTÃO DE ALUNOS         ║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1. Cadastrar novo aluno          ║");
            System.out.println("║  2. Listar todos os alunos        ║");
            System.out.println("║  3. Buscar aluno por ID           ║");
            System.out.println("║  4. Buscar aluno por nome         ║");
            System.out.println("║  5. Atualizar dados do aluno      ║");
            System.out.println("║  6. Excluir aluno                 ║");
            System.out.println("║  7. Consultar CEP (ViaCEP)        ║");
            System.out.println("║  0. Voltar ao menu principal      ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Opção: ");

            String opcao = sc.nextLine().trim();
            switch (opcao) {
                case "1" -> cadastrarAluno();
                case "2" -> listarAlunos();
                case "3" -> buscarPorId();
                case "4" -> buscarPorNome();
                case "5" -> atualizarAluno();
                case "6" -> excluirAluno();
                case "7" -> consultarCep();
                case "0" -> voltar = true;
                default  -> System.out.println("⚠  Opção inválida.");
            }
        }
    }

    private void cadastrarAluno() {
        System.out.println("\n── Cadastro de Aluno ──────────────");
        try {
            System.out.print("Nome completo: ");
            String nome = sc.nextLine().trim();

            System.out.print("CPF (somente números): ");
            String cpf = sc.nextLine().trim();

            System.out.print("CEP (somente números): ");
            String cep = sc.nextLine().trim();

            System.out.print("Data de nascimento (dd/MM/yyyy): ");
            LocalDate nascimento = Validator.parseData(sc.nextLine().trim());

            System.out.print("E-mail: ");
            String email = sc.nextLine().trim();

            System.out.print("Telefone (com DDD): ");
            String telefone = sc.nextLine().trim();

            Aluno aluno = alunoService.cadastrar(nome, cpf, cep, nascimento, email, telefone);
            System.out.println("\n✅ Aluno cadastrado com sucesso!");
            System.out.println(aluno);

        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void listarAlunos() {
        List<Aluno> alunos = alunoService.listarTodos();
        if (alunos.isEmpty()) {
            System.out.println("\n⚠  Nenhum aluno cadastrado.");
            return;
        }
        System.out.println("\n── Alunos Cadastrados (" + alunos.size() + ") ──────────");
        alunos.forEach(System.out::println);
    }

    private void buscarPorId() {
        System.out.print("\nID do aluno: ");
        try {
            Long id = Long.parseLong(sc.nextLine().trim());
            alunoService.buscarPorId(id).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("⚠  Aluno não encontrado.")
            );
        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido. Informe um número.");
        }
    }

    private void buscarPorNome() {
        System.out.print("\nNome (ou parte): ");
        String nome = sc.nextLine().trim();
        List<Aluno> alunos = alunoService.buscarPorNome(nome);
        if (alunos.isEmpty()) {
            System.out.println("⚠  Nenhum aluno encontrado para: " + nome);
        } else {
            alunos.forEach(System.out::println);
        }
    }

    private void atualizarAluno() {
        System.out.print("\nID do aluno a atualizar: ");
        try {
            Long id = Long.parseLong(sc.nextLine().trim());
            alunoService.buscarPorId(id).orElseThrow(
                () -> new RuntimeException("Aluno não encontrado."));

            System.out.println("Deixe em branco para manter o valor atual.");
            System.out.print("Novo nome: ");
            String nome = sc.nextLine().trim();
            System.out.print("Novo e-mail: ");
            String email = sc.nextLine().trim();
            System.out.print("Novo telefone: ");
            String telefone = sc.nextLine().trim();
            System.out.print("Novo CEP (busca ViaCEP): ");
            String cep = sc.nextLine().trim();

            Aluno atualizado = alunoService.atualizar(id,
                nome.isEmpty()     ? null : nome,
                cep.isEmpty()      ? null : cep,
                email.isEmpty()    ? null : email,
                telefone.isEmpty() ? null : telefone);

            System.out.println("\n✅ Aluno atualizado!");
            System.out.println(atualizado);

        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void excluirAluno() {
        System.out.print("\nID do aluno a excluir: ");
        try {
            Long id = Long.parseLong(sc.nextLine().trim());
            alunoService.buscarPorId(id).ifPresentOrElse(a -> {
                System.out.println(a);
                System.out.print("Confirma exclusão? (s/N): ");
                String confirm = sc.nextLine().trim();
                if (confirm.equalsIgnoreCase("s")) {
                    alunoService.deletar(id);
                    System.out.println("✅ Aluno excluído.");
                } else {
                    System.out.println("Operação cancelada.");
                }
            }, () -> System.out.println("⚠  Aluno não encontrado."));
        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void consultarCep() {
        System.out.print("\nDigite o CEP: ");
        String cep = sc.nextLine().trim();
        try {
            ViaCepClient.EnderecoDTO end = alunoService.consultarCep(cep);
            System.out.println("\n📍 Endereço encontrado:");
            System.out.println("   Logradouro : " + end.logradouro);
            System.out.println("   Bairro     : " + end.bairro);
            System.out.println("   Cidade     : " + end.cidade);
            System.out.println("   UF         : " + end.uf);
            System.out.println("   CEP        : " + end.cep);
        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }
}
