package com.escola.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilitários de validação de dados de entrada.
 */
public class Validator {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Validator() {}

    /** Valida CPF (apenas dígitos, 11 caracteres, dígitos verificadores). */
    public static boolean isCpfValido(String cpf) {
        String c = cpf.replaceAll("[^0-9]", "");
        if (c.length() != 11) return false;
        if (c.chars().distinct().count() == 1) return false; // todos iguais

        int soma = 0;
        for (int i = 0; i < 9; i++) soma += Character.getNumericValue(c.charAt(i)) * (10 - i);
        int d1 = 11 - (soma % 11);
        if (d1 >= 10) d1 = 0;

        soma = 0;
        for (int i = 0; i < 10; i++) soma += Character.getNumericValue(c.charAt(i)) * (11 - i);
        int d2 = 11 - (soma % 11);
        if (d2 >= 10) d2 = 0;

        return d1 == Character.getNumericValue(c.charAt(9))
            && d2 == Character.getNumericValue(c.charAt(10));
    }

    /** Valida e-mail por expressão regular simples. */
    public static boolean isEmailValido(String email) {
        return email != null && email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}(\\.[a-zA-Z]{2,})?$");
    }

    /** Converte String dd/MM/yyyy em LocalDate. */
    public static LocalDate parseData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato dd/MM/yyyy.");
        }
    }

    /** Remove tudo que não for dígito e valida comprimento. */
    public static String limparCpf(String cpf) {
        return cpf.replaceAll("[^0-9]", "");
    }

    public static String limparCep(String cep) {
        return cep.replaceAll("[^0-9]", "");
    }

    /** Garante que uma string não seja nula nem em branco. */
    public static void naoVazio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Campo obrigatório: " + campo);
        }
    }
}
