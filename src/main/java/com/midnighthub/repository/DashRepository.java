package com.midnighthub.repository;

import com.midnighthub.entity.Dash;
import com.midnighthub.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface DashRepository extends JpaRepository<Dash, Long> {
    Optional<Dash> findBySlugUrl(String slugUrl);
    long countByUsuario(Usuario usuario);
    List<Dash> findByUsuario(Usuario usuario);
}
