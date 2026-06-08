package com.midnighthub.config;

import com.midnighthub.entity.PlanTipo;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        String email = "fernando@live.com";
        
        // Verifica se a conta modelo já existe
        if (usuarioRepository.findByEmail(email).isEmpty()) {
            Usuario modelo = Usuario.builder()
                    .nome("Fernando Modelo")
                    .email(email)
                    .senha(passwordEncoder.encode("livrelivre"))
                    .plano(PlanTipo.PRO_PLUS) // Começa com o plano mais alto para acesso total
                    .build();
            
            usuarioRepository.save(modelo);
            System.out.println("Conta modelo criada: " + email);
        }
    }
}
