package br.com.aluguel.controller;

import br.com.aluguel.service.AutomovelService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class HomeController {

    /** Quantidade de automóveis exibidos no quadro da página inicial. */
    private static final int AUTOMOVEIS_NA_ABERTURA = 4;

    private final AutomovelService automovelService;

    public HomeController(AutomovelService automovelService) {
        this.automovelService = automovelService;
    }

    /** Página inicial, com uma amostra dos automóveis disponíveis no catálogo. */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("frota", automovelService.listarDisponiveis().stream()
                .limit(AUTOMOVEIS_NA_ABERTURA)
                .toList());
        return "index";
    }

    /**
     * Página exibida pelo Spring Security quando o usuário não tem permissão (HTTP 403).
     * Aceita qualquer método, pois a requisição negada pode ter sido um POST.
     */
    @RequestMapping("/acesso-negado")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String acessoNegado() {
        return "acesso-negado";
    }
}
