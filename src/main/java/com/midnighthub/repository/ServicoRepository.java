package com.midnighthub.repository;

import com.midnighthub.entity.Servico;
import com.midnighthub.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ServicoRepository extends JpaRepository<Servico, Long> {
    long countByDashUsuario(Usuario usuario);
    List<Servico> findByDashUsuarioAndDataVencimentoBefore(Usuario usuario, LocalDate data);
}
