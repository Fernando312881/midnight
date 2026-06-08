package com.midnighthub.service;

import com.midnighthub.entity.PlanTipo;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public Usuario cadastrarMembro(Usuario membro, Usuario criador) {
        validarLimiteMembros(criador);
        
        membro.setCriadoPor(criador);
        membro.setPlano(criador.getPlano()); // Membros herdam o plano do dono
        membro.setSenha(passwordEncoder.encode(membro.getSenha()));
        
        return usuarioRepository.save(membro);
    }

    private void validarLimiteMembros(Usuario criador) {
        PlanTipo plano = criador.getPlano();
        if (plano.isIlimitadoUsuarios()) {
            return;
        }

        // Count sub-users + 1 (the owner themselves)
        long totalUsuarios = usuarioRepository.countByCriadoPor(criador) + 1;
        
        if (totalUsuarios >= plano.getMaxUsuarios()) {
            throw new RuntimeException("Limite de usuários atingido para o plano " + plano.getNome());
        }
    }

    public Usuario atualizarPlano(Long usuarioId, PlanTipo novoPlano) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        usuario.setPlano(novoPlano);
        return usuarioRepository.save(usuario);
    }
}
