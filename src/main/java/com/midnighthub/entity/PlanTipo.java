package com.midnighthub.entity;

import lombok.Getter;

@Getter
public enum PlanTipo {
    STANDARD("Standard", 50, 2, 1, 0.0),
    PRO("Pro", -1, 15, 3, 15.0),
    PRO_PLUS("Pro Plus", -1, -1, -1, 30.0),
    ENTERPRISE("Enterprise", -1, -1, -1, 99.0);

    private final String nome;
    private final int maxProdutos;
    private final int maxDashboards;
    private final int maxUsuarios;
    private final double preco;

    PlanTipo(String nome, int maxProdutos, int maxDashboards, int maxUsuarios, double preco) {
        this.nome = nome;
        this.maxProdutos = maxProdutos;
        this.maxDashboards = maxDashboards;
        this.maxUsuarios = maxUsuarios;
        this.preco = preco;
    }

    public boolean isIlimitadoProdutos() {
        return maxProdutos == -1;
    }

    public boolean isIlimitadoDashboards() {
        return maxDashboards == -1;
    }

    public boolean isIlimitadoUsuarios() {
        return maxUsuarios == -1;
    }
}
