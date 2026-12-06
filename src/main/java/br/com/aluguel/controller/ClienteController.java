package br.com.aluguel.controller;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Emprego;
import br.com.aluguel.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    @GetMapping("/{id}")
    public String detalhar(@PathVariable String id, Model model) {
        model.addAttribute("cliente", service.buscar(id));
        return "clientes/detalhe";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        return exibirFormulario(new Cliente(), model);
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("cliente") Cliente cliente, BindingResult result,
                            Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return exibirFormulario(cliente, model);
        }
        try {
            service.cadastrar(cliente);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return exibirFormulario(cliente, model);
        }
        redirect.addFlashAttribute("sucesso", "Cliente cadastrado com sucesso");
        return "redirect:/clientes";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable String id, Model model) {
        return exibirFormulario(service.buscar(id), model);
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable String id, @Valid @ModelAttribute("cliente") Cliente cliente,
                            BindingResult result, Model model, RedirectAttributes redirect) {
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
        redirect.addFlashAttribute("sucesso", "Cliente atualizado com sucesso");
        return "redirect:/clientes/" + id;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable String id, RedirectAttributes redirect) {
        service.excluir(id);
        redirect.addFlashAttribute("sucesso", "Cliente excluído com sucesso");
        return "redirect:/clientes";
    }

    private String exibirFormulario(Cliente cliente, Model model) {
        while (cliente.getEmpregos().size() < Cliente.MAX_EMPREGOS) {
            cliente.getEmpregos().add(new Emprego());
        }
        model.addAttribute("cliente", cliente);
        model.addAttribute("maxEmpregos", Cliente.MAX_EMPREGOS);
        return "clientes/form";
    }
}
