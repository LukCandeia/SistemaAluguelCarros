package br.com.aluguel.model;

import br.com.aluguel.exception.RegraNegocioException;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido de aluguel feito por um cliente para um automóvel em um período.
 *
 * <p>O período vai da data de retirada ({@code dataInicio}) à data de devolução
 * ({@code dataFim}); o número de diárias é a diferença entre as duas. Nomes e descrição
 * do veículo são copiados na criação para exibição e para preservar o histórico mesmo
 * que o automóvel seja alterado depois.
 */
@Document(collection = "pedidos")
public class Pedido {

    @Id
    private String id;

    @Indexed
    private String clienteId;
    private String clienteNome;

    @Indexed
    private String automovelId;
    private String automovelDescricao;
    private Proprietario proprietarioAutomovel;
    private BigDecimal valorDiaria;

    private LocalDate dataInicio;
    private LocalDate dataFim;
    private LocalDateTime dataCriacao;

    @Indexed
    private StatusPedido status;

    /** Agente que avaliou o pedido; preenchido na avaliação financeira. */
    private String agenteResponsavelId;
    private String agenteResponsavelNome;

    private AvaliacaoFinanceira avaliacao;

    private List<HistoricoStatus> historicoStatus = new ArrayList<>();

    /**
     * Muda o status validando a transição e registra a mudança no histórico.
     *
     * @throws RegraNegocioException se a transição não for permitida
     */
    public void alterarStatus(StatusPedido novo, LocalDateTime quando, String responsavel) {
        if (status != null && !status.podeTransitarPara(novo)) {
            throw new RegraNegocioException(
                    "Não é possível alterar o pedido de \"" + status.getDescricao() + "\" para \""
                            + novo.getDescricao() + "\"");
        }
        status = novo;
        historicoStatus.add(new HistoricoStatus(novo, quando, responsavel));
    }

    /**
     * Registra a avaliação financeira, define o agente responsável e muda o status
     * conforme o parecer. Só é possível avaliar pedidos em análise.
     */
    public void registrarAvaliacao(AvaliacaoFinanceira avaliacao, String responsavel) {
        if (status != StatusPedido.EM_ANALISE) {
            throw new RegraNegocioException("Apenas pedidos em análise podem ser avaliados");
        }
        alterarStatus(avaliacao.getParecer().getStatusResultante(), avaliacao.getDataAnalise(), responsavel);
        this.avaliacao = avaliacao;
        this.agenteResponsavelId = avaliacao.getAgenteId();
        this.agenteResponsavelNome = avaliacao.getAgenteNome();
    }

    public long getQuantidadeDiarias() {
        return ChronoUnit.DAYS.between(dataInicio, dataFim);
    }

    public BigDecimal getValorTotal() {
        return valorDiaria.multiply(BigDecimal.valueOf(getQuantidadeDiarias()));
    }

    public boolean isEditavel() {
        return status == StatusPedido.EM_ANALISE;
    }

    public boolean isCancelavel() {
        return status != null && status.podeTransitarPara(StatusPedido.CANCELADO);
    }

    public boolean isConfirmavel() {
        return status == StatusPedido.APROVADO;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getClienteId() { return clienteId; }
    public void setClienteId(String clienteId) { this.clienteId = clienteId; }
    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
    public String getAutomovelId() { return automovelId; }
    public void setAutomovelId(String automovelId) { this.automovelId = automovelId; }
    public String getAutomovelDescricao() { return automovelDescricao; }
    public void setAutomovelDescricao(String automovelDescricao) { this.automovelDescricao = automovelDescricao; }
    public Proprietario getProprietarioAutomovel() { return proprietarioAutomovel; }
    public void setProprietarioAutomovel(Proprietario proprietarioAutomovel) { this.proprietarioAutomovel = proprietarioAutomovel; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(BigDecimal valorDiaria) { this.valorDiaria = valorDiaria; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    public StatusPedido getStatus() { return status; }
    public void setStatus(StatusPedido status) { this.status = status; }
    public String getAgenteResponsavelId() { return agenteResponsavelId; }
    public void setAgenteResponsavelId(String agenteResponsavelId) { this.agenteResponsavelId = agenteResponsavelId; }
    public String getAgenteResponsavelNome() { return agenteResponsavelNome; }
    public void setAgenteResponsavelNome(String agenteResponsavelNome) { this.agenteResponsavelNome = agenteResponsavelNome; }
    public AvaliacaoFinanceira getAvaliacao() { return avaliacao; }
    public void setAvaliacao(AvaliacaoFinanceira avaliacao) { this.avaliacao = avaliacao; }
    public List<HistoricoStatus> getHistoricoStatus() { return historicoStatus; }
    public void setHistoricoStatus(List<HistoricoStatus> historicoStatus) { this.historicoStatus = historicoStatus; }
}
