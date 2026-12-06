package br.com.aluguel.controller;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.Proprietario;
import br.com.aluguel.security.UsuarioAutenticado;
import br.com.aluguel.service.AutomovelService;
import br.com.aluguel.service.ProprietarioService;
import jakarta.validation.Valid;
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
 * Catálogo e manutenção de automóveis. Clientes e agentes cadastram veículos próprios;
 * o proprietário é definido a partir do usuário logado.
 */
@Controller
@RequestMapping("/automoveis")
public class AutomovelController {

    private final AutomovelService service;
    private final ProprietarioService proprietarioService;

    public AutomovelController(AutomovelService service, ProprietarioService proprietarioService) {
        this.service = service;
        this.proprietarioService = proprietarioService;
    }

    @GetMapping
    public String catalogo(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("automoveis", service.listarDisponiveis());
        model.addAttribute("eu", proprietarioService.doUsuario(usuario.getId()));
        return "automoveis/catalogo";
    }

    @GetMapping("/meus")
    public String meus(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("automoveis", service.listarDoProprietario(proprietarioService.doUsuario(usuario.getId())));
        return "automoveis/meus";
    }

    @GetMapping("/{id}")
    public String detalhar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                           Model model) {
        Automovel automovel = service.buscar(id);
        model.addAttribute("automovel", automovel);
        model.addAttribute("ehProprietario",
                automovel.getProprietario().mesmoQue(proprietarioService.doUsuario(usuario.getId())));
        model.addAttribute("podeAlugar", usuario.isCliente() && automovel.isDisponivelParaAluguel()
                && !automovel.getProprietario().mesmoQue(proprietarioService.doUsuario(usuario.getId())));
        return "automoveis/detalhe";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("automovel", new Automovel());
        return "automoveis/form";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("automovel") Automovel automovel, BindingResult result,
                            @AuthenticationPrincipal UsuarioAutenticado usuario, Model model,
                            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "automoveis/form";
        }
        try {
            Automovel salvo = service.cadastrar(automovel, proprietarioService.doUsuario(usuario.getId()));
            redirect.addFlashAttribute("sucesso", "Automóvel cadastrado com sucesso");
            return "redirect:/automoveis/" + salvo.getId();
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return "automoveis/form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                         Model model) {
        model.addAttribute("automovel", service.buscarDoProprietario(id, eu(usuario)));
        return "automoveis/form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable String id, @Valid @ModelAttribute("automovel") Automovel automovel,
                            BindingResult result, @AuthenticationPrincipal UsuarioAutenticado usuario,
                            Model model, RedirectAttributes redirect) {
        Proprietario eu = eu(usuario);
        service.buscarDoProprietario(id, eu);
        automovel.setId(id);
        if (result.hasErrors()) {
            return "automoveis/form";
        }
        try {
            service.atualizar(id, automovel, eu);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return "automoveis/form";
        }
        redirect.addFlashAttribute("sucesso", "Automóvel atualizado com sucesso");
        return "redirect:/automoveis/" + id;
    }

    @PostMapping("/{id}/disponibilidade")
    public String alternarDisponibilidade(@PathVariable String id,
                                          @AuthenticationPrincipal UsuarioAutenticado usuario,
                                          RedirectAttributes redirect) {
        Automovel automovel = service.alternarDisponibilidade(id, eu(usuario));
        redirect.addFlashAttribute("sucesso", automovel.isDisponivelParaAluguel()
                ? "Automóvel disponível no catálogo" : "Automóvel retirado do catálogo");
        return "redirect:/automoveis/" + id;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado usuario,
                          RedirectAttributes redirect) {
        try {
            service.excluir(id, eu(usuario));
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/automoveis/" + id;
        }
        redirect.addFlashAttribute("sucesso", "Automóvel excluído");
        return "redirect:/automoveis/meus";
    }

    private Proprietario eu(UsuarioAutenticado usuario) {
        return proprietarioService.doUsuario(usuario.getId());
    }
}
