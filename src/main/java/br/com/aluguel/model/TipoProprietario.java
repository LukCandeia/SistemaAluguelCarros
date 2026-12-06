package br.com.aluguel.model;

/**
 * Tipo do proprietário de um automóvel. CLIENTE referencia um {@link Cliente};
 * EMPRESA e BANCO referenciam um {@link Agente} do tipo correspondente.
 */
public enum TipoProprietario {
    CLIENTE("Cliente"),
    EMPRESA("Empresa"),
    BANCO("Banco");

    private final String descricao;

    TipoProprietario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static TipoProprietario de(TipoAgente tipoAgente) {
        return tipoAgente == TipoAgente.BANCO ? BANCO : EMPRESA;
    }
}
