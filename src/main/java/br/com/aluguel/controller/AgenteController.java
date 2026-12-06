package br.com.aluguel.controller;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.TipoAgente;
import br.com.aluguel.security.UsuarioAutenticado;
import br.com.aluguel.service.AgenteService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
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
 * Consulta e manutenção de agentes. Qualquer usuário autenticado consulta um agente;
 * apenas o próprio agente edita ou exclui seu cadastro. A listagem é restrita a agentes
 * (ver {@link br.com.aluguel.security.SecurityConfig}).
 */
@Controller
@RequestMapping("/agentes")
public class AgenteController {

    private final AgenteService service;

    public AgenteController(AgenteService service) {
        this.service = service;
    }

    @ModelAttribute("tiposAgente")
    public TipoAgente[] tiposAgente() {
        return TipoAgente.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("agentes", service.listar());
        return "agentes/lista";
    }

    /** Atalho do menu "Meu cadastro" para o agente logado. */
    @GetMapping("/meu")
    public String meuCadastro(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        Agente agente = service.buscarPorUsuario(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException("Apenas agentes possuem este cadastro"));
        return "redirect:/agentes/" + agente.getId();
    }

    @GetMapping("/{id}")
    public String detalhar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                           Model model) {
        Agente agente = service.buscar(id);
        model.addAttribute("agente", agente);
        model.addAttribute("podeEditar", ehDono(agente, usuario));
        return "agentes/detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                         Model model) {
        Agente agente = service.buscar(id);
        exigirDono(agente, usuario);
        model.addAttribute("agente", agente);
        return "agentes/form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable String id, @Valid @ModelAttribute("agente") Agente agente,
                            BindingResult result, @AuthenticationPrincipal UsuarioAutenticado usuario,
                            Model model, RedirectAttributes redirect) {
        exigirDono(service.buscar(id), usuario);
        agente.setId(id);
        if (result.hasErrors()) {
            return "agentes/form";
        }
        try {
            service.atualizar(id, agente);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return "agentes/form";
        }
        redirect.addFlashAttribute("sucesso", "Cadastro atualizado com sucesso");
        return "redirect:/agentes/" + id;
    }

    /** Exclui o próprio cadastro e encerra a sessão. */
    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                          HttpServletRequest request, RedirectAttributes redirect) throws ServletException {
        exigirDono(service.buscar(id), usuario);
        service.excluir(id);
        request.logout();
        redirect.addFlashAttribute("sucesso", "Cadastro excluído");
        return "redirect:/login";
    }

    private static boolean ehDono(Agente agente, UsuarioAutenticado usuario) {
        return usuario.getId().equals(agente.getUsuarioId());
    }

    private static void exigirDono(Agente agente, UsuarioAutenticado usuario) {
        if (!ehDono(agente, usuario)) {
            throw new AccessDeniedException("Acesso negado a este agente");
        }
    }
}
