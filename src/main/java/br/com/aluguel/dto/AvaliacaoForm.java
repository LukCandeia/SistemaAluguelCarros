package br.com.aluguel.dto;

import br.com.aluguel.model.Parecer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Parecer e justificativa informados pelo agente na avaliação financeira.
 */
public class AvaliacaoForm {

    @NotNull(message = "Informe o parecer")
    private Parecer parecer;

    @NotBlank(message = "Informe a justificativa")
    @Size(max = 1000, message = "A justificativa deve ter no máximo 1000 caracteres")
    private String observacao;

    public Parecer getParecer() { return parecer; }
    public void setParecer(Parecer parecer) { this.parecer = parecer; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
