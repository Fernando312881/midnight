package com.midnighthub.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/")
    public String index() {
        // Se o usuário já estiver logado e tentar acessar a Home, 
        // você pode decidir se quer deixá-lo na Home ou mandá-lo para o Dashboard.
        // Por enquanto, vamos carregar o index.html (Landing Page).
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        // Se já estiver logado, não precisa ver a tela de login de novo
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/dashboard";
        }
        return "login";
    }
}
