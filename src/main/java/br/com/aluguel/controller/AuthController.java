package br.com.aluguel.controller;

import br.com.aluguel.dto.CadastroAgenteForm;
import br.com.aluguel.dto.CadastroClienteForm;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.TipoAgente;
import br.com.aluguel.service.AgenteService;
import br.com.aluguel.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Login e autocadastro. O processamento do login em si é feito pelo Spring Security.
 */
@Controller
public class AuthController {

    private final ClienteService clienteService;
    private final AgenteService agenteService;

    public AuthController(ClienteService clienteService, AgenteService agenteService) {
        this.clienteService = clienteService;
        this.agenteService = agenteService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/cadastro/cliente")
    public String cadastroCliente(Model model) {
        return exibirCadastro(new CadastroClienteForm(), model);
    }

    @PostMapping("/cadastro/cliente")
    public String cadastrarCliente(@Valid @ModelAttribute("form") CadastroClienteForm form, BindingResult result,
                                   Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return exibirCadastro(form, model);
        }
        try {
            clienteService.cadastrar(form.getCliente(), form.getEmail(), form.getSenha());
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirCadastro(form, model);
        }
        redirect.addFlashAttribute("sucesso", "Cadastro realizado. Entre com seu e-mail e senha.");
        return "redirect:/login";
    }

    @GetMapping("/cadastro/agente")
    public String cadastroAgente(Model model) {
        return exibirCadastro(new CadastroAgenteForm(), model);
    }

    @PostMapping("/cadastro/agente")
    public String cadastrarAgente(@Valid @ModelAttribute("form") CadastroAgenteForm form, BindingResult result,
                                  Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return exibirCadastro(form, model);
        }
        try {
            agenteService.cadastrar(form.getAgente(), form.getEmail(), form.getSenha());
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirCadastro(form, model);
        }
        redirect.addFlashAttribute("sucesso", "Cadastro realizado. Entre com seu e-mail e senha.");
        return "redirect:/login";
    }

    private String exibirCadastro(CadastroAgenteForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("tiposAgente", TipoAgente.values());
        return "auth/cadastro-agente";
    }

    private String exibirCadastro(CadastroClienteForm form, Model model) {
        ClienteController.completarVinculos(form.getCliente());
        model.addAttribute("form", form);
        model.addAttribute("maxEmpregos", Cliente.MAX_EMPREGOS);
        return "auth/cadastro-cliente";
    }
}
