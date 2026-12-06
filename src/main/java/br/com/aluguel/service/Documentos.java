package br.com.aluguel.service;

/**
 * Utilitário para normalizar documentos (CPF, CNPJ) antes de gravar e comparar.
 */
final class Documentos {

    private Documentos() {
    }

    static String somenteDigitos(String valor) {
        return valor == null ? null : valor.replaceAll("\\D", "");
    }
}
