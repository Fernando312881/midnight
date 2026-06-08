package com.midnighthub.service;

import com.midnighthub.entity.PlanTipo;
import com.midnighthub.entity.Servico;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ServicoService {

    private final ServicoRepository servicoRepository;

    public Servico saveServico(Servico servico, Usuario usuario) {
        validarLimite(usuario);
        return servicoRepository.save(servico);
    }

    public void deleteServico(Long id) {
        servicoRepository.deleteById(id);
    }

    private void validarLimite(Usuario usuario) {
        PlanTipo plano = usuario.getPlano();
        if (plano.isIlimitadoProdutos()) {
            return;
        }

        long count = servicoRepository.countByDashUsuario(usuario);
        if (count >= plano.getMaxProdutos()) {
            throw new RuntimeException("Limite de produtos atingido para o plano " + plano.getNome());
        }
    }
}
