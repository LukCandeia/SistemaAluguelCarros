package br.com.aluguel.controller;

import br.com.aluguel.dto.AvaliacaoForm;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.Parecer;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.security.UsuarioAutenticado;
import br.com.aluguel.service.AgenteService;
import br.com.aluguel.service.AvaliacaoService;
import br.com.aluguel.service.ClienteService;
import br.com.aluguel.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Avaliação financeira dos pedidos. Todas as rotas exigem perfil AGENTE
 * (ver {@link br.com.aluguel.security.SecurityConfig}).
 */
@Controller
@RequestMapping("/avaliacoes")
public class AvaliacaoController {

    private final AvaliacaoService service;
    private final PedidoService pedidoService;
    private final AgenteService agenteService;
    private final ClienteService clienteService;

    public AvaliacaoController(AvaliacaoService service, PedidoService pedidoService,
                               AgenteService agenteService, ClienteService clienteService) {
        this.service = service;
        this.pedidoService = pedidoService;
        this.agenteService = agenteService;
        this.clienteService = clienteService;
    }

    @ModelAttribute("pareceres")
    public Parecer[] pareceres() {
        return Parecer.values();
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("pendentes", service.listarPendentes());
        model.addAttribute("avaliados", service.listarAvaliadosPor(agente(usuario)));
        return "avaliacoes/lista";
    }

    @GetMapping("/{pedidoId}")
    public String formulario(@PathVariable String pedidoId, Model model) {
        return exibirFormulario(pedidoService.buscar(pedidoId), new AvaliacaoForm(), model);
    }

    @PostMapping("/{pedidoId}")
    public String avaliar(@PathVariable String pedidoId, @Valid @ModelAttribute("form") AvaliacaoForm form,
                          BindingResult result, @AuthenticationPrincipal UsuarioAutenticado usuario,
                          Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return exibirFormulario(pedidoService.buscar(pedidoId), form, model);
        }
        try {
            Pedido pedido = service.avaliar(pedidoId, agente(usuario), form.getParecer(),
                    form.getObservacao(), usuario.getUsername());
            redirect.addFlashAttribute("sucesso", "Pedido " + pedido.getStatus().getDescricao().toLowerCase());
            return "redirect:/avaliacoes";
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirFormulario(pedidoService.buscar(pedidoId), form, model);
        }
    }

    private String exibirFormulario(Pedido pedido, AvaliacaoForm form, Model model) {
        model.addAttribute("pedido", pedido);
        model.addAttribute("cliente", clienteService.buscar(pedido.getClienteId()));
        model.addAttribute("form", form);
        return "avaliacoes/form";
    }

    private Agente agente(UsuarioAutenticado usuario) {
        return agenteService.buscarPorUsuario(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException("Apenas agentes avaliam pedidos"));
    }
}
