package br.com.aluguel.controller;

import br.com.aluguel.dto.ContratoForm;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.ContratoCredito;
import br.com.aluguel.model.SituacaoCredito;
import br.com.aluguel.security.UsuarioAutenticado;
import br.com.aluguel.service.AgenteService;
import br.com.aluguel.service.ContratoCreditoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Contratos de crédito, gerenciados pelos agentes do tipo Banco. O cliente visualiza o
 * contrato no detalhe do próprio pedido.
 */
@Controller
@RequestMapping("/contratos")
public class ContratoCreditoController {

    private final ContratoCreditoService service;
    private final PedidoService pedidoService;
    private final AgenteService agenteService;

    public ContratoCreditoController(ContratoCreditoService service, PedidoService pedidoService,
                                     AgenteService agenteService) {
        this.service = service;
        this.pedidoService = pedidoService;
        this.agenteService = agenteService;
    }

    @ModelAttribute("situacoes")
    public SituacaoCredito[] situacoes() {
        return SituacaoCredito.values();
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("contratos", service.listarDoBanco(banco(usuario)));
        return "contratos/lista";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam String pedidoId, @AuthenticationPrincipal UsuarioAutenticado usuario,
                       Model model) {
        banco(usuario);
        ContratoForm form = new ContratoForm();
        form.setPedidoId(pedidoId);
        form.setValorFinanciado(pedidoService.buscar(pedidoId).getValorTotal());
        return exibirFormulario(form, model);
    }

    @PostMapping
    public String conceder(@Valid @ModelAttribute("form") ContratoForm form, BindingResult result,
                           @AuthenticationPrincipal UsuarioAutenticado usuario, Model model,
                           RedirectAttributes redirect) {
        Agente banco = banco(usuario);
        if (result.hasErrors()) {
            return exibirFormulario(form, model);
        }
        try {
            ContratoCredito contrato = service.conceder(banco, form.getPedidoId(), form.getValorFinanciado(),
                    form.getPrazoMeses(), form.getTaxaJurosMensal());
            redirect.addFlashAttribute("sucesso", "Contrato de crédito concedido");
            return "redirect:/contratos/" + contrato.getId();
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirFormulario(form, model);
        }
    }

    @GetMapping("/{id}")
    public String detalhar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                           Model model) {
        ContratoCredito contrato = service.buscar(id);
        model.addAttribute("contrato", contrato);
        model.addAttribute("ehBancoConcedente", contrato.getBancoId().equals(banco(usuario).getId()));
        return "contratos/detalhe";
    }

    @PostMapping("/{id}/situacao")
    public String alterarSituacao(@PathVariable String id, @RequestParam SituacaoCredito situacao,
                                  @AuthenticationPrincipal UsuarioAutenticado usuario,
                                  RedirectAttributes redirect) {
        service.alterarSituacao(id, banco(usuario), situacao);
        redirect.addFlashAttribute("sucesso", "Situação do contrato atualizada");
        return "redirect:/contratos/" + id;
    }

    private String exibirFormulario(ContratoForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("pedido", pedidoService.buscar(form.getPedidoId()));
        return "contratos/form";
    }

    /** Agente logado, exigindo que seja do tipo Banco. */
    private Agente banco(UsuarioAutenticado usuario) {
        Agente agente = agenteService.buscarPorUsuario(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException("Apenas agentes acessam contratos"));
        if (!agente.isBanco()) {
            throw new AccessDeniedException("Apenas bancos gerenciam contratos de crédito");
        }
        return agente;
    }
}
