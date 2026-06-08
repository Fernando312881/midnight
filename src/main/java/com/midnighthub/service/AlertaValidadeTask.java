package com.midnighthub.service;

import com.midnighthub.entity.PlanTipo;
import com.midnighthub.entity.Servico;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.ServicoRepository;
import com.midnighthub.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertaValidadeTask {

    private final UsuarioRepository usuarioRepository;
    private final ServicoRepository servicoRepository;
    // private final JavaMailSender mailSender; // Esqueleto/Stub

    /**
     * Roda diariamente às 07:00 para o plano PRO_PLUS
     */
    @Scheduled(cron = "0 0 7 * * *")
    public void verificarValidadeProPlus() {
        processarAlertas(PlanTipo.PRO_PLUS);
    }

    /**
     * Roda toda segunda-feira às 07:00 para o plano PRO
     */
    @Scheduled(cron = "0 0 7 * * MON")
    public void verificarValidadeProSemanal() {
        processarAlertas(PlanTipo.PRO);
    }

    private void processarAlertas(PlanTipo plano) {
        // Buscar usuários (empresas) do plano específico
        List<Usuario> usuarios = usuarioRepository.findAll().stream()
                .filter(u -> u.getPlano() == plano)
                .toList();

        LocalDate dataLimite = LocalDate.now().plusDays(30);

        for (Usuario usuario : usuarios) {
            List<Servico> vencendo = servicoRepository.findByDashUsuarioAndDataVencimentoBefore(usuario, dataLimite.plusDays(1));

            if (!vencendo.isEmpty()) {
                dispararEmailAlerta(usuario, vencendo);
            }
        }
    }

    // Método buscarServicosVencendo removido pois usamos o repository agora

    private void dispararEmailAlerta(Usuario usuario, List<Servico> servicos) {
        System.out.println("Disparando e-mail de alerta para: " + usuario.getEmail());
        System.out.println("Serviços a vencer: " + servicos.size());
        
        // Exemplo de Stub para JavaMailSender
        /*
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(usuario.getEmail());
        message.setSubject("Alerta de Vencimento de Serviços - Midnight Hub");
        message.setText("Olá " + usuario.getNome() + ",\n\nOs seguintes serviços vencem em breve:\n" + 
                        servicos.stream().map(s -> "- " + s.getTipoServico() + " (" + s.getDataVencimento() + ")").collect(Collectors.joining("\n")));
        mailSender.send(message);
        */
    }
}
