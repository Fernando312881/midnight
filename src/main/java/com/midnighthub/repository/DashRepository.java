package com.midnighthub.repository;

import com.midnighthub.entity.Dash;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DashRepository extends JpaRepository<Dash, Long> {
    Optional<Dash> findBySlugUrl(String slugUrl);
}
