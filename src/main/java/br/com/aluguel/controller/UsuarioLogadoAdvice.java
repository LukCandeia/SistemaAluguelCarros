package br.com.aluguel.controller;

import br.com.aluguel.model.Agente;
import br.com.aluguel.security.UsuarioAutenticado;
import br.com.aluguel.service.AgenteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Disponibiliza para todas as views o usuário logado (ou null) e se ele é um banco,
 * informações usadas na barra de navegação.
 */
@ControllerAdvice
public class UsuarioLogadoAdvice {

    private final AgenteService agenteService;

    public UsuarioLogadoAdvice(AgenteService agenteService) {
        this.agenteService = agenteService;
    }

    @ModelAttribute("usuarioLogado")
    public UsuarioAutenticado usuarioLogado(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return usuario;
    }

    @ModelAttribute("usuarioEhBanco")
    public boolean usuarioEhBanco(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return usuario != null && usuario.isAgente()
                && agenteService.buscarPorUsuario(usuario.getId()).map(Agente::isBanco).orElse(false);
    }
}
