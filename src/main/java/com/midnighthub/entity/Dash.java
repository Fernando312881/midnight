package com.midnighthub.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "dashes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Dash {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "nome_cliente", nullable = false)
    private String nomeCliente;

    @Column(name = "nome_empresa")
    private String nomeEmpresa;

    @Column(name = "contato")
    private String contato;

    @Column(name = "servico_ativo", nullable = false)
    private String servicoAtivo;

    @Column(name = "slug_url", nullable = false, unique = true)
    private String slugUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDash status = StatusDash.ONLINE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DashTipo tipo = DashTipo.NORMAL;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Dash parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<Dash> subDashes;

    @OneToMany(mappedBy = "dash", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Servico> servicos;
}
