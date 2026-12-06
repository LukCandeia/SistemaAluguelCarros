package br.com.aluguel.controller;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Emprego;
import br.com.aluguel.security.UsuarioAutenticado;
import br.com.aluguel.service.ClienteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.ServletException;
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
 * Consulta e manutenção de clientes.
 *
 * <p>Agentes consultam qualquer cliente (necessário para a análise financeira).
 * Um cliente vê, edita e exclui apenas o próprio cadastro. A criação de clientes
 * acontece pelo autocadastro, em {@link AuthController}.
 */
@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", service.listar());
        return "clientes/lista";
    }

    /** Atalho do menu "Meu cadastro" para o cliente logado. */
    @GetMapping("/meu")
    public String meuCadastro(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        Cliente cliente = service.buscarPorUsuario(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException("Apenas clientes possuem cadastro"));
        return "redirect:/clientes/" + cliente.getId();
    }

    @GetMapping("/{id}")
    public String detalhar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                           Model model) {
        Cliente cliente = service.buscar(id);
        if (!usuario.isAgente()) {
            exigirDono(cliente, usuario);
        }
        model.addAttribute("cliente", cliente);
        model.addAttribute("podeEditar", ehDono(cliente, usuario));
        return "clientes/detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                         Model model) {
        Cliente cliente = service.buscar(id);
        exigirDono(cliente, usuario);
        return exibirFormulario(cliente, model);
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable String id, @Valid @ModelAttribute("cliente") Cliente cliente,
                            BindingResult result, @AuthenticationPrincipal UsuarioAutenticado usuario,
                            Model model, RedirectAttributes redirect) {
        exigirDono(service.buscar(id), usuario);
        cliente.setId(id);
        if (result.hasErrors()) {
            return exibirFormulario(cliente, model);
        }
        try {
            service.atualizar(id, cliente);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirFormulario(cliente, model);
        }
        redirect.addFlashAttribute("sucesso", "Cadastro atualizado com sucesso");
        return "redirect:/clientes/" + id;
    }

    /** Exclui o próprio cadastro e encerra a sessão. */
    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                          HttpServletRequest request, RedirectAttributes redirect) throws ServletException {
        exigirDono(service.buscar(id), usuario);
        try {
            service.excluir(id);
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/clientes/" + id;
        }
        request.logout();
        redirect.addFlashAttribute("sucesso", "Cadastro excluído");
        return "redirect:/login";
    }

    /** Garante sempre {@value Cliente#MAX_EMPREGOS} linhas de vínculo no formulário. */
    static void completarVinculos(Cliente cliente) {
        while (cliente.getEmpregos().size() < Cliente.MAX_EMPREGOS) {
            cliente.getEmpregos().add(new Emprego());
        }
    }

    private String exibirFormulario(Cliente cliente, Model model) {
        completarVinculos(cliente);
        model.addAttribute("cliente", cliente);
        model.addAttribute("maxEmpregos", Cliente.MAX_EMPREGOS);
        return "clientes/form";
    }

    private static boolean ehDono(Cliente cliente, UsuarioAutenticado usuario) {
        return usuario.getId().equals(cliente.getUsuarioId());
    }

    private static void exigirDono(Cliente cliente, UsuarioAutenticado usuario) {
        if (!ehDono(cliente, usuario)) {
            throw new AccessDeniedException("Acesso negado a este cliente");
        }
    }
}
