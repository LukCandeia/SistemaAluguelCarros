package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.Proprietario;
import br.com.aluguel.model.TipoProprietario;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.repository.AutomovelRepository;
import br.com.aluguel.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutomovelServiceTest {

    private static final Proprietario CLIENTE = new Proprietario(TipoProprietario.CLIENTE, "c1", "Ana");
    private static final Proprietario BANCO = new Proprietario(TipoProprietario.BANCO, "a1", "Banco");

    @Mock
    private AutomovelRepository repository;

    @Mock
    private PedidoRepository pedidoRepository;

    private AutomovelService service;
    private Automovel automovel;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T12:00:00Z"), ZoneId.of("UTC"));
        service = new AutomovelService(repository, pedidoRepository, clock);
        automovel = new Automovel();
        automovel.setMarca("Fiat");
        automovel.setModelo("Argo");
        automovel.setAno(2024);
        automovel.setPlaca("abc-1d23");
        automovel.setMatricula(" 12345678900 ");
        automovel.setValorDiaria(new BigDecimal("120"));
    }

    @Test
    void cadastraComProprietarioDoUsuarioEPlacaNormalizada() {
        when(repository.save(any(Automovel.class))).thenAnswer(inv -> inv.getArgument(0));

        Automovel salvo = service.cadastrar(automovel, CLIENTE);

        assertThat(salvo.getProprietario().mesmoQue(CLIENTE)).isTrue();
        assertThat(salvo.getPlaca()).isEqualTo("ABC1D23");
        assertThat(salvo.getMatricula()).isEqualTo("12345678900");
        assertThat(salvo.isDisponivelParaAluguel()).isTrue();
    }

    @Test
    void rejeitaPlacaDuplicada() {
        when(repository.existsByPlaca("ABC1D23")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(automovel, CLIENTE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("placa");
        verify(repository, never()).save(any());
    }

    @Test
    void rejeitaAnoMuitoNoFuturo() {
        automovel.setAno(2028);

        assertThatThrownBy(() -> service.cadastrar(automovel, CLIENTE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("2027");
    }

    @Test
    void apenasOProprietarioAltera() {
        automovel.setProprietario(CLIENTE);
        when(repository.findById("1")).thenReturn(Optional.of(automovel));

        assertThatThrownBy(() -> service.excluir("1", BANCO))
                .isInstanceOf(AccessDeniedException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void naoExcluiAutomovelComPedidoAtivo() {
        automovel.setProprietario(CLIENTE);
        when(repository.findById("1")).thenReturn(Optional.of(automovel));
        when(pedidoRepository.existsByAutomovelIdAndStatusIn("1", StatusPedido.ATIVOS)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir("1", CLIENTE)).isInstanceOf(RegraNegocioException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void atualizacaoMantemProprietarioEDisponibilidade() {
        Automovel atual = new Automovel();
        atual.setProprietario(BANCO);
        atual.setDisponivelParaAluguel(false);
        automovel.setProprietario(CLIENTE);
        when(repository.findById("1")).thenReturn(Optional.of(atual));
        when(repository.save(any(Automovel.class))).thenAnswer(inv -> inv.getArgument(0));

        Automovel salvo = service.atualizar("1", automovel, BANCO);

        assertThat(salvo.getProprietario().mesmoQue(BANCO)).isTrue();
        assertThat(salvo.isDisponivelParaAluguel()).isFalse();
    }

    @Test
    void alternaDisponibilidade() {
        automovel.setProprietario(CLIENTE);
        when(repository.findById("1")).thenReturn(Optional.of(automovel));
        when(repository.save(any(Automovel.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.alternarDisponibilidade("1", CLIENTE).isDisponivelParaAluguel()).isFalse();
    }
}
