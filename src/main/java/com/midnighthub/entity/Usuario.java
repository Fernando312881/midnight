package com.midnighthub.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanTipo plano = PlanTipo.STANDARD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.OWNER;

    private String logoUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por_id")
    private Usuario criadoPor;

    @OneToMany(mappedBy = "criadoPor", cascade = CascadeType.ALL)
    private List<Usuario> subUsuarios;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    private List<Dash> dashes;

    @ManyToMany
    @JoinTable(
        name = "funcionario_acessos",
        joinColumns = @JoinColumn(name = "usuario_id"),
        inverseJoinColumns = @JoinColumn(name = "dash_id")
    )
    private List<Dash> dashboardsAcessiveis;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "managed_dash_id")
    private Dash managedDash;
}
