package com.escola.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Cliente para a API pública ViaCEP (https://viacep.com.br).
 * Busca endereço completo a partir de um CEP informado.
 */
public class ViaCepClient {

    private static final String BASE_URL = "https://viacep.com.br/ws/%s/json/";
    private static final Gson gson = new Gson();

    private ViaCepClient() {}

    /**
     * Consulta o CEP e retorna um objeto EnderecoDTO com os dados.
     * Lança IllegalArgumentException se o CEP for inválido ou não encontrado.
     */
    public static EnderecoDTO buscarCep(String cep) {
        String cepLimpo = cep.replaceAll("[^0-9]", "");

        if (cepLimpo.length() != 8) {
            throw new IllegalArgumentException("CEP inválido. Informe 8 dígitos numéricos.");
        }

        try {
            String endpoint = String.format(BASE_URL, cepLimpo);
            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();
            if (status != 200) {
                throw new RuntimeException("Erro ao consultar ViaCEP. HTTP " + status);
            }

            InputStreamReader reader = new InputStreamReader(conn.getInputStream());
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            reader.close();

            if (json.has("erro") && json.get("erro").getAsBoolean()) {
                throw new IllegalArgumentException("CEP não encontrado: " + cepLimpo);
            }

            EnderecoDTO endereco = new EnderecoDTO();
            endereco.cep        = cepLimpo;
            endereco.logradouro = getStr(json, "logradouro");
            endereco.bairro     = getStr(json, "bairro");
            endereco.cidade     = getStr(json, "localidade");
            endereco.uf         = getStr(json, "uf");

            return endereco;

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Falha na consulta ao ViaCEP: " + e.getMessage(), e);
        }
    }

    private static String getStr(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull()
                ? obj.get(key).getAsString()
                : "";
    }

    /** DTO simples para endereço retornado pela API. */
    public static class EnderecoDTO {
        public String cep;
        public String logradouro;
        public String bairro;
        public String cidade;
        public String uf;

        @Override
        public String toString() {
            return String.format("CEP: %s | %s, %s - %s/%s",
                    cep, logradouro, bairro, cidade, uf);
        }
    }
}
