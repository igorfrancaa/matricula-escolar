package com.escola.menu;

import com.escola.model.Matricula;
import com.escola.service.MatriculaService;

import java.util.List;
import java.util.Scanner;

/**
 * Menu interativo para operações CRUD de Matrículas.
 */
public class MenuMatricula {

    private final MatriculaService matriculaService = new MatriculaService();
    private final Scanner sc;

    public MenuMatricula(Scanner sc) {
        this.sc = sc;
    }

    public void exibir() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n╔══════════════════════════════════╗");
            System.out.println("║       GESTÃO DE MATRÍCULAS       ║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1. Nova matrícula                ║");
            System.out.println("║  2. Listar todas as matrículas    ║");
            System.out.println("║  3. Buscar matrícula por ID       ║");
            System.out.println("║  4. Matrículas de um aluno        ║");
            System.out.println("║  5. Filtrar por status            ║");
            System.out.println("║  6. Atualizar matrícula           ║");
            System.out.println("║  7. Alterar status da matrícula   ║");
            System.out.println("║  8. Excluir matrícula             ║");
            System.out.println("║  0. Voltar ao menu principal      ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Opção: ");

            String opcao = sc.nextLine().trim();
            switch (opcao) {
                case "1" -> novaMatricula();
                case "2" -> listarTodas();
                case "3" -> buscarPorId();
                case "4" -> matriculasPorAluno();
                case "5" -> filtrarPorStatus();
                case "6" -> atualizarMatricula();
                case "7" -> alterarStatus();
                case "8" -> excluirMatricula();
                case "0" -> voltar = true;
                default  -> System.out.println("⚠  Opção inválida.");
            }
        }
    }

    private void novaMatricula() {
        System.out.println("\n── Nova Matrícula ─────────────────");
        try {
            System.out.print("ID do aluno: ");
            Long alunoId = Long.parseLong(sc.nextLine().trim());

            System.out.print("Curso: ");
            String curso = sc.nextLine().trim();

            System.out.println("Turnos disponíveis: " + MatriculaService.TURNOS);
            System.out.print("Turno: ");
            String turno = sc.nextLine().trim();

            System.out.print("Série/Ano (ex: 1º ANO): ");
            String serie = sc.nextLine().trim();

            System.out.print("Observações (opcional): ");
            String obs = sc.nextLine().trim();

            Matricula m = matriculaService.criar(alunoId, curso, turno, serie,
                    obs.isEmpty() ? null : obs);
            System.out.println("\n✅ Matrícula criada com sucesso!");
            System.out.println(m);

        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void listarTodas() {
        List<Matricula> lista = matriculaService.listarTodas();
        if (lista.isEmpty()) {
            System.out.println("\n⚠  Nenhuma matrícula cadastrada.");
            return;
        }
        System.out.println("\n── Matrículas (" + lista.size() + ") ────────────────");
        lista.forEach(System.out::println);
    }

    private void buscarPorId() {
        System.out.print("\nID da matrícula: ");
        try {
            Long id = Long.parseLong(sc.nextLine().trim());
            matriculaService.buscarPorId(id).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("⚠  Matrícula não encontrada.")
            );
        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        }
    }

    private void matriculasPorAluno() {
        System.out.print("\nID do aluno: ");
        try {
            Long alunoId = Long.parseLong(sc.nextLine().trim());
            List<Matricula> lista = matriculaService.listarPorAluno(alunoId);
            if (lista.isEmpty()) {
                System.out.println("⚠  Nenhuma matrícula encontrada para este aluno.");
            } else {
                lista.forEach(System.out::println);
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        }
    }

    private void filtrarPorStatus() {
        System.out.println("Status disponíveis: " + MatriculaService.STATUS);
        System.out.print("Status: ");
        String status = sc.nextLine().trim();
        try {
            List<Matricula> lista = matriculaService.listarPorStatus(status);
            if (lista.isEmpty()) {
                System.out.println("⚠  Nenhuma matrícula com status: " + status);
            } else {
                lista.forEach(System.out::println);
            }
        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private void atualizarMatricula() {
        System.out.print("\nID da matrícula a atualizar: ");
        try {
            Long id = Long.parseLong(sc.nextLine().trim());
            System.out.println("Deixe em branco para manter o valor atual.");

            System.out.print("Novo curso: ");
            String curso = sc.nextLine().trim();

            System.out.println("Turnos: " + MatriculaService.TURNOS);
            System.out.print("Novo turno: ");
            String turno = sc.nextLine().trim();

            System.out.print("Nova série: ");
            String serie = sc.nextLine().trim();

            System.out.print("Observações: ");
            String obs = sc.nextLine().trim();

            Matricula m = matriculaService.atualizar(id,
                curso.isEmpty()  ? null : curso,
                turno.isEmpty()  ? null : turno,
                serie.isEmpty()  ? null : serie,
                obs.isEmpty()    ? null : obs);

            System.out.println("\n✅ Matrícula atualizada!");
            System.out.println(m);

        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void alterarStatus() {
        System.out.print("\nID da matrícula: ");
        try {
            Long id = Long.parseLong(sc.nextLine().trim());
            System.out.println("Status disponíveis: " + MatriculaService.STATUS);
            System.out.print("Novo status: ");
            String status = sc.nextLine().trim();

            Matricula m = matriculaService.atualizarStatus(id, status);
            System.out.println("✅ Status atualizado para: " + m.getStatus());

        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void excluirMatricula() {
        System.out.print("\nID da matrícula a excluir: ");
        try {
            Long id = Long.parseLong(sc.nextLine().trim());
            matriculaService.buscarPorId(id).ifPresentOrElse(m -> {
                System.out.println(m);
                System.out.print("Confirma exclusão? (s/N): ");
                if (sc.nextLine().trim().equalsIgnoreCase("s")) {
                    matriculaService.deletar(id);
                    System.out.println("✅ Matrícula excluída.");
                } else {
                    System.out.println("Operação cancelada.");
                }
            }, () -> System.out.println("⚠  Matrícula não encontrada."));
        } catch (NumberFormatException e) {
            System.out.println("❌ ID inválido.");
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }
}
