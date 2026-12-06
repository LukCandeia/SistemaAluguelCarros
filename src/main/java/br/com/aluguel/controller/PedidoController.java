package br.com.aluguel.controller;

import br.com.aluguel.dto.PedidoForm;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.security.UsuarioAutenticado;
import br.com.aluguel.service.AutomovelService;
import br.com.aluguel.service.AgenteService;
import br.com.aluguel.service.ClienteService;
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
 * Pedidos de aluguel do ponto de vista do cliente. Agentes podem visualizar o detalhe
 * de qualquer pedido; as demais operações são exclusivas do cliente dono do pedido.
 */
@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;
    private final ClienteService clienteService;
    private final AutomovelService automovelService;
    private final ContratoCreditoService contratoService;
    private final AgenteService agenteService;

    public PedidoController(PedidoService service, ClienteService clienteService,
                            AutomovelService automovelService, ContratoCreditoService contratoService,
                            AgenteService agenteService) {
        this.service = service;
        this.clienteService = clienteService;
        this.automovelService = automovelService;
        this.contratoService = contratoService;
        this.agenteService = agenteService;
    }

    @GetMapping
    public String meusPedidos(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("pedidos", service.listarDoCliente(cliente(usuario)));
        return "pedidos/lista";
    }

    @GetMapping("/{id}")
    public String detalhar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                           Model model) {
        Pedido pedido = usuario.isAgente() ? service.buscar(id) : service.buscarDoCliente(id, cliente(usuario));
        model.addAttribute("pedido", pedido);
        model.addAttribute("ehDono", usuario.isCliente());
        model.addAttribute("contrato", contratoService.buscarPorPedido(id).orElse(null));
        boolean ehBanco = usuario.isAgente() && agenteService.buscarPorUsuario(usuario.getId())
                .map(Agente::isBanco).orElse(false);
        model.addAttribute("podeConcederContrato", ehBanco && contratoService.podeReceberContrato(pedido));
        return "pedidos/detalhe";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam String automovelId, Model model) {
        PedidoForm form = new PedidoForm();
        form.setAutomovelId(automovelId);
        return exibirFormulario(form, null, model);
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("form") PedidoForm form, BindingResult result,
                        @AuthenticationPrincipal UsuarioAutenticado usuario, Model model,
                        RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return exibirFormulario(form, null, model);
        }
        try {
            Pedido pedido = service.criar(cliente(usuario), form.getAutomovelId(),
                    form.getDataInicio(), form.getDataFim(), usuario.getUsername());
            redirect.addFlashAttribute("sucesso", "Pedido enviado para análise");
            return "redirect:/pedidos/" + pedido.getId();
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirFormulario(form, null, model);
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                         Model model) {
        Pedido pedido = service.buscarDoCliente(id, cliente(usuario));
        PedidoForm form = new PedidoForm();
        form.setAutomovelId(pedido.getAutomovelId());
        form.setDataInicio(pedido.getDataInicio());
        form.setDataFim(pedido.getDataFim());
        return exibirFormulario(form, id, model);
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable String id, @Valid @ModelAttribute("form") PedidoForm form,
                            BindingResult result, @AuthenticationPrincipal UsuarioAutenticado usuario,
                            Model model, RedirectAttributes redirect) {
        Cliente cliente = cliente(usuario);
        form.setAutomovelId(service.buscarDoCliente(id, cliente).getAutomovelId());
        if (result.hasErrors()) {
            return exibirFormulario(form, id, model);
        }
        try {
            service.editarPeriodo(id, cliente, form.getDataInicio(), form.getDataFim());
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirFormulario(form, id, model);
        }
        redirect.addFlashAttribute("sucesso", "Período do pedido atualizado");
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                           RedirectAttributes redirect) {
        return executar(id, redirect, "Pedido cancelado",
                () -> service.cancelar(id, cliente(usuario), usuario.getUsername()));
    }

    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                            RedirectAttributes redirect) {
        return executar(id, redirect, "Contrato em execução",
                () -> service.confirmarExecucao(id, cliente(usuario), usuario.getUsername()));
    }

    private String executar(String id, RedirectAttributes redirect, String mensagem, Runnable acao) {
        try {
            acao.run();
            redirect.addFlashAttribute("sucesso", mensagem);
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    private String exibirFormulario(PedidoForm form, String pedidoId, Model model) {
        Automovel automovel = automovelService.buscar(form.getAutomovelId());
        model.addAttribute("form", form);
        model.addAttribute("automovel", automovel);
        model.addAttribute("pedidoId", pedidoId);
        return "pedidos/form";
    }

    private Cliente cliente(UsuarioAutenticado usuario) {
        return clienteService.buscarPorUsuario(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException("Apenas clientes fazem pedidos"));
    }
}
