package com.midnighthub.controller;

import com.midnighthub.entity.Dash;
import com.midnighthub.entity.UserRole;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.DashRepository;
import com.midnighthub.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/enterprise")
@RequiredArgsConstructor
public class EnterpriseController {

    private final UsuarioRepository usuarioRepository;
    private final DashRepository dashRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/funcionarios")
    public String dashboardFuncionarios(@AuthenticationPrincipal UserDetails userDetails, 
                                       @RequestParam(required = false) Long dashId,
                                       Model model) {
        Usuario logado = getUsuarioLogado(userDetails);
        
        // Apenas Owner ou Manager podem ver esta tela
        if (logado.getRole() == UserRole.EMPLOYEE) {
            return "redirect:/dashboard?error=acesso_negado";
        }

        // Buscar funcionários e gerentes criados por este Owner (ou pelo Owner do Manager logado)
        Usuario owner = (logado.getRole() == UserRole.OWNER) ? logado : logado.getCriadoPor();
        List<Usuario> subUsuarios = usuarioRepository.findByCriadoPor(owner);
        
        // Também incluir os sub-usuários criados pelos gerentes deste owner
        List<Usuario> gerentes = subUsuarios.stream()
                .filter(u -> u.getRole() == UserRole.MANAGER)
                .collect(Collectors.toList());
        
        for (Usuario gerente : gerentes) {
            subUsuarios.addAll(usuarioRepository.findByCriadoPor(gerente));
        }

        model.addAttribute("funcionarios", subUsuarios.stream().distinct().collect(Collectors.toList()));
        model.addAttribute("dashboards", dashRepository.findByUsuario(owner));
        model.addAttribute("selectedDashId", dashId);
        model.addAttribute("logado", logado);
        return "dashboard-funcionarios";
    }

    @PostMapping("/cadastrar")
    public String cadastrarSubUsuario(@AuthenticationPrincipal UserDetails userDetails, 
                                     @RequestParam String nome, 
                                     @RequestParam String email, 
                                     @RequestParam String senha, 
                                     @RequestParam UserRole role,
                                     @RequestParam(required = false) List<Long> dashIds,
                                     @RequestParam(required = false) Long managedDashId,
                                     @RequestParam(required = false) Long contextDashId) {
        Usuario logado = getUsuarioLogado(userDetails);

        // Validação de Hierarquia
        if (role == UserRole.MANAGER && logado.getRole() != UserRole.OWNER) {
            return "redirect:/enterprise/funcionarios?error=permissao_gerente";
        }

        if (usuarioRepository.findByEmail(email).isPresent()) {
            return "redirect:/enterprise/funcionarios?error=email_duplicado" + (contextDashId != null ? "&dashId=" + contextDashId : "");
        }

        Usuario novo = Usuario.builder()
                .nome(nome)
                .email(email)
                .senha(passwordEncoder.encode(senha))
                .role(role)
                .plano(logado.getPlano())
                .criadoPor(logado)
                .build();

        if (dashIds != null && !dashIds.isEmpty()) {
            List<Dash> dashes = dashRepository.findAllById(dashIds);
            novo.setDashboardsAcessiveis(dashes);
        }

        if (role == UserRole.MANAGER && managedDashId != null) {
            Dash dash = dashRepository.findById(managedDashId)
                    .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));
            novo.setManagedDash(dash);
        }

        usuarioRepository.save(novo);
        return "redirect:/enterprise/funcionarios?success" + (contextDashId != null ? "&dashId=" + contextDashId : "");
    }

    @PostMapping("/atribuir-acesso")
    public String atribuirAcesso(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam Long funcionarioId,
                                 @RequestParam(required = false) List<Long> dashIds,
                                 @RequestParam(required = false) Long contextDashId) {
        Usuario logado = getUsuarioLogado(userDetails);
        Usuario funcionario = usuarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        // Se dashIds for nulo, significa que removeu todos os acessos
        if (dashIds == null) {
            funcionario.setDashboardsAcessiveis(new java.util.ArrayList<>());
        } else {
            List<Dash> dashes = dashRepository.findAllById(dashIds);
            funcionario.setDashboardsAcessiveis(dashes);
        }
        
        usuarioRepository.save(funcionario);

        return "redirect:/enterprise/funcionarios?acessoAtualizado" + (contextDashId != null ? "&dashId=" + contextDashId : "");
    }

    private Usuario getUsuarioLogado(UserDetails userDetails) {
        return usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }
}
