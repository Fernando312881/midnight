package com.midnighthub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "servicos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dash_id", nullable = false)
    private Dash dash;

    @NotBlank
    @Column(name = "tipo_servico", nullable = false)
    private String tipoServico;

    @Column(name = "tipo_hospedagem")
    private String tipoHospedagem;

    @Column(name = "provedor")
    private String provedor;

    @NotBlank
    @Column(name = "usuario_email", nullable = false)
    private String usuarioEmail;

    @Column(name = "link_acesso")
    private String linkAcesso;

    @Column(name = "foto_custom_url")
    private String fotoCustomUrl;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    // Campos legados marcados como opcionais para não quebrar o banco antigo
    @Column(name = "email_acesso", nullable = true)
    private String emailAcesso;

    @Column(name = "valor", nullable = true)
    private java.math.BigDecimal valor;
}
