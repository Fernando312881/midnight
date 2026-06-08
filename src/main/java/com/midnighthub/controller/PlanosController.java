package com.midnighthub.controller;

import com.midnighthub.entity.PlanTipo;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/dashboard/planos")
@RequiredArgsConstructor
public class PlanosController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String exibirPlanos(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        model.addAttribute("usuario", usuario);
        model.addAttribute("planoAtual", usuario.getPlano());
        return "planos";
    }

    @PostMapping("/mudar")
    public String mudarPlano(@AuthenticationPrincipal UserDetails userDetails, @RequestParam PlanTipo novoPlano) {
        Usuario usuario = getUsuarioLogado(userDetails);
        
        // Agora a mudança de plano é direta, sem integração externa
        usuario.setPlano(novoPlano);
        usuarioRepository.save(usuario);
        
        return "redirect:/dashboard/planos?sucesso";
    }

    private Usuario getUsuarioLogado(UserDetails userDetails) {
        return usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }
}
