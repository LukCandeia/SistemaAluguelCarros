package br.com.aluguel.controller;

import br.com.aluguel.security.UsuarioAutenticado;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Disponibiliza o usuário logado (ou null) para todas as views, usado na barra de navegação.
 */
@ControllerAdvice
public class UsuarioLogadoAdvice {

    @ModelAttribute("usuarioLogado")
    public UsuarioAutenticado usuarioLogado(
        @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return usuario;
    }
}
