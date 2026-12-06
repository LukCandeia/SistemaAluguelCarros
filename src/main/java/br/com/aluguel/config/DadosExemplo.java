package br.com.aluguel.config;

import br.com.aluguel.model.Agente;
import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Emprego;
import br.com.aluguel.model.Endereco;
import br.com.aluguel.model.Parecer;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.Proprietario;
import br.com.aluguel.model.TipoAgente;
import br.com.aluguel.model.TipoProprietario;
import br.com.aluguel.repository.UsuarioRepository;
import br.com.aluguel.service.AgenteService;
import br.com.aluguel.service.AutomovelService;
import br.com.aluguel.service.AvaliacaoService;
import br.com.aluguel.service.ClienteService;
import br.com.aluguel.service.ContratoCreditoService;
import br.com.aluguel.service.PedidoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Popula o banco com dados de demonstração na primeira execução (quando não há usuários).
 *
 * <p>Os dados são criados pelos próprios services, portanto respeitam todas as regras de
 * negócio. Pode ser desligado com {@code app.dados-exemplo.habilitado=false}.
 * As credenciais estão documentadas no README; todas usam a senha {@value #SENHA}.
 */
@Component
@ConditionalOnProperty(name = "app.dados-exemplo.habilitado", havingValue = "true", matchIfMissing = true)
public class DadosExemplo implements ApplicationRunner {

    static final String SENHA = "senha123";
    private static final Logger log = LoggerFactory.getLogger(DadosExemplo.class);

    private final UsuarioRepository usuarioRepository;
    private final ClienteService clienteService;
    private final AgenteService agenteService;
    private final AutomovelService automovelService;
    private final PedidoService pedidoService;
    private final AvaliacaoService avaliacaoService;
    private final ContratoCreditoService contratoService;
    private final Clock clock;

    public DadosExemplo(UsuarioRepository usuarioRepository, ClienteService clienteService,
                        AgenteService agenteService, AutomovelService automovelService,
                        PedidoService pedidoService, AvaliacaoService avaliacaoService,
                        ContratoCreditoService contratoService, Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.clienteService = clienteService;
        this.agenteService = agenteService;
        this.automovelService = automovelService;
        this.pedidoService = pedidoService;
        this.avaliacaoService = avaliacaoService;
        this.contratoService = contratoService;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        log.info("Banco vazio: criando dados de exemplo");

        Cliente ana = clienteService.cadastrar(cliente("Ana Souza", "52998224725", "MG-12.345.678",
                "Analista de Sistemas", List.of(new Emprego("Tech Minas Ltda", new BigDecimal("6500")),
                        new Emprego("Consultoria autônoma", new BigDecimal("1800")))), "ana@exemplo.com", SENHA);
        Cliente bruno = clienteService.cadastrar(cliente("Bruno Lima", "16899535009", "MG-98.765.432",
                "Professor", List.of(new Emprego("Escola Estadual Central", new BigDecimal("3900")))),
                "bruno@exemplo.com", SENHA);

        Agente locadora = agenteService.cadastrar(agente("Locadora Central", "11222333000181", TipoAgente.EMPRESA),
                "locadora@exemplo.com", SENHA);
        Agente banco = agenteService.cadastrar(agente("Banco Horizonte", "11444777000161", TipoAgente.BANCO),
                "banco@exemplo.com", SENHA);

        Proprietario pLocadora = new Proprietario(TipoProprietario.EMPRESA, locadora.getId(), locadora.getNome());
        Proprietario pBanco = new Proprietario(TipoProprietario.BANCO, banco.getId(), banco.getNome());
        Proprietario pAna = new Proprietario(TipoProprietario.CLIENTE, ana.getId(), ana.getNome());

        Automovel argo = automovelService.cadastrar(automovel("Fiat", "Argo", 2024, "ABC1D23", "00011122233", "150"), pLocadora);
        Automovel corolla = automovelService.cadastrar(automovel("Toyota", "Corolla", 2025, "BRA2E19", "00011122244", "280"), pLocadora);
        automovelService.cadastrar(automovel("Jeep", "Compass", 2023, "QWE4R56", "00011122255", "320"), pBanco);
        Automovel gol = automovelService.cadastrar(automovel("Volkswagen", "Gol", 2019, "XYZ9876", "00011122266", "90"), pAna);

        LocalDate hoje = LocalDate.now(clock);

        pedidoService.criar(bruno, argo.getId(), hoje.plusDays(5), hoje.plusDays(9), "bruno@exemplo.com");

        Pedido aprovado = pedidoService.criar(ana, corolla.getId(), hoje.plusDays(3), hoje.plusDays(8), "ana@exemplo.com");
        avaliacaoService.avaliar(aprovado.getId(), banco, Parecer.APROVADO,
                "Renda compatível com o valor do aluguel.", "banco@exemplo.com");
        contratoService.conceder(banco, aprovado.getId(), new BigDecimal("1000"), 6, new BigDecimal("1.2"));

        Pedido reprovado = pedidoService.criar(bruno, gol.getId(), hoje.plusDays(2), hoje.plusDays(4), "bruno@exemplo.com");
        avaliacaoService.avaliar(reprovado.getId(), locadora, Parecer.REPROVADO,
                "Comprometimento de renda acima do limite.", "locadora@exemplo.com");

        Pedido cancelado = pedidoService.criar(ana, argo.getId(), hoje.plusDays(15), hoje.plusDays(17), "ana@exemplo.com");
        pedidoService.cancelar(cancelado.getId(), ana, "ana@exemplo.com");

        log.info("Dados de exemplo criados. Senha de todos os usuários: {}", SENHA);
    }

    private static Cliente cliente(String nome, String cpf, String rg, String profissao, List<Emprego> empregos) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setCpf(cpf);
        c.setRg(rg);
        c.setProfissao(profissao);
        c.setEndereco(endereco("Rua da Bahia", "1200"));
        c.setEmpregos(new ArrayList<>(empregos));
        return c;
    }

    private static Agente agente(String nome, String cnpj, TipoAgente tipo) {
        Agente a = new Agente();
        a.setNome(nome);
        a.setCnpj(cnpj);
        a.setTipo(tipo);
        a.setTelefone("(31) 3222-1000");
        a.setEndereco(endereco("Avenida Afonso Pena", "3000"));
        return a;
    }

    private static Automovel automovel(String marca, String modelo, int ano, String placa, String matricula,
                                       String diaria) {
        Automovel a = new Automovel();
        a.setMarca(marca);
        a.setModelo(modelo);
        a.setAno(ano);
        a.setPlaca(placa);
        a.setMatricula(matricula);
        a.setValorDiaria(new BigDecimal(diaria));
        return a;
    }

    private static Endereco endereco(String logradouro, String numero) {
        Endereco e = new Endereco();
        e.setLogradouro(logradouro);
        e.setNumero(numero);
        e.setBairro("Centro");
        e.setCidade("Belo Horizonte");
        e.setUf("MG");
        e.setCep("30130-000");
        return e;
    }
}
