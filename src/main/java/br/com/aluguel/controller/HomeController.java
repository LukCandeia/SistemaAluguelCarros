package br.com.aluguel.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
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
