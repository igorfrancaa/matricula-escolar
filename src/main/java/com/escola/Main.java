package com.escola;

import com.escola.menu.MenuAluno;
import com.escola.menu.MenuMatricula;
import com.escola.util.JPAUtil;

import java.util.Scanner;

/**
 * Ponto de entrada do Sistema de Matrícula Escolar.
 */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE MATRÍCULA ESCOLAR v1.0      ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("  Inicializando conexão com o banco...");

        try {
            // Testa a conexão com o banco logo no início
            JPAUtil.getFactory();
            System.out.println("  ✅ Banco de dados conectado com sucesso!\n");
        } catch (Exception e) {
            System.out.println("  ❌ ERRO ao conectar ao banco de dados:");
            System.out.println("     " + e.getMessage());
            System.out.println("\n  Verifique as configurações no arquivo .env");
            System.exit(1);
        }

        MenuAluno menuAluno       = new MenuAluno(sc);
        MenuMatricula menuMatricula = new MenuMatricula(sc);

        boolean rodando = true;
        while (rodando) {
            System.out.println("\n╔══════════════════════════════════════════╗");
            System.out.println("║            MENU PRINCIPAL                ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  1. Gerenciar Alunos                      ║");
            System.out.println("║  2. Gerenciar Matrículas                  ║");
            System.out.println("║  0. Sair                                  ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print("Opção: ");

            String opcao = sc.nextLine().trim();
            switch (opcao) {
                case "1" -> menuAluno.exibir();
                case "2" -> menuMatricula.exibir();
                case "0" -> {
                    rodando = false;
                    System.out.println("\n👋 Sistema encerrado. Até logo!");
                }
                default -> System.out.println("⚠  Opção inválida.");
            }
        }

        JPAUtil.close();
        sc.close();
    }
}
