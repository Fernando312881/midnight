package com.midnighthub.controller;

import com.midnighthub.entity.Dash;
import com.midnighthub.entity.Servico;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.DashRepository;
import com.midnighthub.repository.ServicoRepository;
import com.midnighthub.repository.UsuarioRepository;
import com.midnighthub.service.DashService;
import com.midnighthub.service.ServicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashRepository dashRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicoRepository servicoRepository;
    private final DashService dashService;
    private final ServicoService servicoService;

    @GetMapping
    public String index(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        
        java.util.List<Dash> dashes;
        if (usuario.getRole() == com.midnighthub.entity.UserRole.EMPLOYEE) {
            dashes = usuario.getDashboardsAcessiveis();
        } else if (usuario.getRole() == com.midnighthub.entity.UserRole.MANAGER && usuario.getManagedDash() != null) {
            // Manager vê o dashboard principal que gerencia + todos os sub-dashboards dele
            dashes = new java.util.ArrayList<>();
            dashes.add(usuario.getManagedDash());
            dashes.addAll(usuario.getManagedDash().getSubDashes());
        } else {
            dashes = usuario.getDashes();
        }
        
        int limite = usuario.getPlano().getMaxDashboards();
        
        // Marcar dashboards como bloqueados se excederem o limite (ex: após um downgrade)
        for (int i = 0; i < dashes.size(); i++) {
            Dash dash = dashes.get(i);
            if (limite != -1 && i >= limite) {
                dash.setStatus(com.midnighthub.entity.StatusDash.BLOQUEADO);
            } else if (dash.getStatus() == com.midnighthub.entity.StatusDash.BLOQUEADO) {
                // Se estava bloqueado mas agora cabe no plano, volta a ser Online
                dash.setStatus(com.midnighthub.entity.StatusDash.ONLINE);
            }
        }
        
        model.addAttribute("dashes", dashes);
        model.addAttribute("nomeUsuario", usuario.getNome());
        model.addAttribute("planoUsuario", usuario.getPlano());
        model.addAttribute("roleUsuario", usuario.getRole());
        return "dashboard";
    }

    // Método removido pois os limites agora estão no Enum PlanTipo

    @GetMapping("/novo")
    public String novoForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        
        // Verificar limite de dashboards
        if (atingiuLimiteDashboards(usuario)) {
            return "redirect:/dashboard?error=limite";
        }
        
        model.addAttribute("dash", new Dash());
        return "dash-form";
    }

    @PostMapping("/salvar")
    public String salvar(@AuthenticationPrincipal UserDetails userDetails, Dash dash) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            
            // Se for um Manager criando um dash, ele automaticamente se torna um sub-dash do dash que ele gerencia
            if (usuario.getRole() == com.midnighthub.entity.UserRole.MANAGER && usuario.getManagedDash() != null) {
                dash.setParent(usuario.getManagedDash());
                dash.setUsuario(usuario.getManagedDash().getUsuario()); // O dono continua sendo o Owner
            } else {
                dash.setUsuario(usuario);
            }
            
            dashService.saveDash(dash, dash.getUsuario());
            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            return "redirect:/dashboard?error=limite";
        }
    }

    @GetMapping("/gerenciar/{id}")
    public String gerenciar(@PathVariable Long id, Model model) {
        Dash dash = dashRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));
        model.addAttribute("dash", dash);
        return "dash-detail";
    }

    @GetMapping("/gerenciar/{id}/servico/novo")
    public String novoServico(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        Dash dash = dashRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));
        
        Usuario usuario = getUsuarioLogado(userDetails);
        
        Servico servico = new Servico();
        servico.setDash(dash);
        
        model.addAttribute("servico", servico);
        model.addAttribute("dashId", id);
        model.addAttribute("planoUsuario", usuario.getPlano());
        return "servico-form";
    }

    @PostMapping("/servico/salvar")
    public String salvarServico(@AuthenticationPrincipal UserDetails userDetails, Servico servico, @RequestParam Long dashId) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            if (usuario.getRole() == com.midnighthub.entity.UserRole.EMPLOYEE) {
                return "redirect:/dashboard/gerenciar/" + dashId + "?error=permissao";
            }
            Dash dash = dashRepository.findById(dashId)
                    .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));
            servico.setDash(dash);
            servicoService.saveServico(servico, usuario);
            return "redirect:/dashboard/gerenciar/" + dashId;
        } catch (RuntimeException e) {
            return "redirect:/dashboard/gerenciar/" + dashId + "?error=limite";
        }
    }

    @PostMapping("/gerenciar/{dashId}/servico/excluir/{servicoId}")
    public String excluirServico(@PathVariable Long dashId, @PathVariable Long servicoId, @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuarioLogado(userDetails);
        if (usuario.getRole() == com.midnighthub.entity.UserRole.EMPLOYEE) {
            return "redirect:/dashboard/gerenciar/" + dashId + "?error=permissao";
        }
        Dash dash = dashRepository.findById(dashId)
                .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));

        if (!dash.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("Acesso negado");
        }

        Servico servico = servicoRepository.findById(servicoId)
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado"));

        if (!servico.getDash().getId().equals(dash.getId())) {
            throw new RuntimeException("Serviço não pertence a este dashboard");
        }

        servicoService.deleteServico(servicoId);
        return "redirect:/dashboard/gerenciar/" + dashId + "?servicoExcluido";
    }

    @PostMapping("/excluir/{id}")
    @jakarta.transaction.Transactional
    public String excluir(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            if (usuario.getRole() == com.midnighthub.entity.UserRole.EMPLOYEE) {
                return "redirect:/dashboard?error=permissao";
            }
            Dash dash = dashRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));
            
            // Verificar se o dashboard pertence ao usuário logado
            if (dash.getUsuario() == null || !dash.getUsuario().getId().equals(usuario.getId())) {
                return "redirect:/dashboard?error=acesso_negado";
            }
            
            dashRepository.delete(dash);
            return "redirect:/dashboard?excluido";
        } catch (Exception e) {
            e.printStackTrace(); // Para logar o erro no console do servidor
            return "redirect:/dashboard?error=delete_failed";
        }
    }

    @PostMapping("/gerenciar/{id}/status")
    public String atualizarStatus(@PathVariable Long id, @RequestParam com.midnighthub.entity.StatusDash novoStatus, @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuarioLogado(userDetails);
        if (usuario.getRole() == com.midnighthub.entity.UserRole.EMPLOYEE) {
            return "redirect:/dashboard/gerenciar/" + id + "?error=permissao";
        }
        Dash dash = dashRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));

        if (!dash.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("Acesso negado");
        }

        // Não permitir mudar para bloqueado manualmente ou se já estiver bloqueado (o sistema cuida disso)
        if (dash.getStatus() != com.midnighthub.entity.StatusDash.BLOQUEADO && novoStatus != com.midnighthub.entity.StatusDash.BLOQUEADO) {
            dash.setStatus(novoStatus);
            dashRepository.save(dash);
        }

        return "redirect:/dashboard/gerenciar/" + id + "?statusAtualizado";
    }

    private Usuario getUsuarioLogado(UserDetails userDetails) {
        return usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    private boolean atingiuLimiteDashboards(Usuario usuario) {
        int totalDashes = usuario.getDashes().size();
        int max = usuario.getPlano().getMaxDashboards();
        return max != -1 && totalDashes >= max;
    }
}
