package br.com.aluguel.model;

import java.util.Objects;

/**
 * Referência polimórfica ao proprietário de um automóvel. O nome é copiado no momento
 * do cadastro apenas para exibição, evitando uma consulta extra por veículo listado.
 */
public class Proprietario {

    private TipoProprietario tipo;
    private String referenciaId;
    private String nome;

    public Proprietario() {
    }

    public Proprietario(TipoProprietario tipo, String referenciaId, String nome) {
        this.tipo = tipo;
        this.referenciaId = referenciaId;
        this.nome = nome;
    }

    /** Dois proprietários são o mesmo quando apontam para o mesmo documento do mesmo tipo. */
    public boolean mesmoQue(Proprietario outro) {
        return outro != null && tipo == outro.tipo && Objects.equals(referenciaId, outro.referenciaId);
    }

    public TipoProprietario getTipo() { return tipo; }
    public void setTipo(TipoProprietario tipo) { this.tipo = tipo; }
    public String getReferenciaId() { return referenciaId; }
    public void setReferenciaId(String referenciaId) { this.referenciaId = referenciaId; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
