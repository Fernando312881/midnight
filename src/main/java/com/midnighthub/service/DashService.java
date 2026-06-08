package com.midnighthub.service;

import com.midnighthub.entity.Dash;
import com.midnighthub.entity.PlanTipo;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.DashRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashService {

    private final DashRepository dashRepository;

    public Dash saveDash(Dash dash, Usuario usuario) {
        validarLimite(usuario);
        
        dash.setUsuario(usuario);
        
        // Lógica de Slug (movida do controller)
        if (dash.getSlugUrl() == null || dash.getSlugUrl().isEmpty()) {
            String baseSlug = dash.getNomeCliente();
            if (dash.getNomeEmpresa() != null && !dash.getNomeEmpresa().isEmpty()) {
                baseSlug += "-" + dash.getNomeEmpresa();
            }
            
            String slug = baseSlug.toLowerCase()
                    .replaceAll("[^a-z0-9]", "-")
                    .replaceAll("-+", "-")
                    .replaceAll("^-|-$", "");
            
            slug += "-" + (int)(Math.random() * 1000);
            dash.setSlugUrl(slug);
        }
        
        return dashRepository.save(dash);
    }

    private void validarLimite(Usuario usuario) {
        PlanTipo plano = usuario.getPlano();
        if (plano.isIlimitadoDashboards()) {
            return;
        }

        long count = dashRepository.countByUsuario(usuario);
        if (count >= plano.getMaxDashboards()) {
            throw new RuntimeException("Limite de dashboards atingido para o plano " + plano.getNome());
        }
    }
}
