package com.midnighthub.controller;

import com.midnighthub.entity.Dash;
import com.midnighthub.entity.Servico;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.DashRepository;
import com.midnighthub.repository.ServicoRepository;
import com.midnighthub.repository.UsuarioRepository;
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

    @GetMapping
    public String index(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        
        java.util.List<Dash> dashes = usuario.getDashes();
        int limite = getLimitePlan(usuario.getPlano());
        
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
        return "dashboard";
    }

    private int getLimitePlan(com.midnighthub.entity.Plano plano) {
        switch (plano) {
            case STANDARD: return 5;
            case PRO: return 15;
            case PRO_PLUS: return -1; // Ilimitado
            default: return 0;
        }
    }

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
        Usuario usuario = getUsuarioLogado(userDetails);
        
        // Verificar limite de dashboards novamente no POST por segurança
        if (atingiuLimiteDashboards(usuario)) {
            return "redirect:/dashboard?error=limite";
        }

        dash.setUsuario(usuario);
        
        // Geração automática do Slug
        String baseSlug = dash.getNomeCliente();
        if (dash.getNomeEmpresa() != null && !dash.getNomeEmpresa().isEmpty()) {
            baseSlug += "-" + dash.getNomeEmpresa();
        }
        
        // Limpar o slug (remover acentos, espaços e caracteres especiais)
        String slug = baseSlug.toLowerCase()
                .replaceAll("[^a-z0-9]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
        
        // Adiciona um sufixo aleatório curto para garantir que o link seja único
        slug += "-" + (int)(Math.random() * 1000);
        
        dash.setSlugUrl(slug);
        
        dashRepository.save(dash);
        return "redirect:/dashboard";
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
    public String salvarServico(Servico servico, @RequestParam Long dashId) {
        Dash dash = dashRepository.findById(dashId)
                .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));
        servico.setDash(dash);
        servicoRepository.save(servico);
        return "redirect:/dashboard/gerenciar/" + dashId;
    }

    @PostMapping("/excluir/{id}")
    @jakarta.transaction.Transactional
    public String excluir(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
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
        switch (usuario.getPlano()) {
            case STANDARD:
                return totalDashes >= 5;
            case PRO:
                return totalDashes >= 15;
            case PRO_PLUS:
                return false; // Ilimitado
            default:
                return true;
        }
    }
}
