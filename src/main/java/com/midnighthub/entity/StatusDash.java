package com.midnighthub.entity;

public enum StatusDash {
    ONLINE("Online"),
    MANUTENCAO("Em Manutenção"),
    BLOQUEADO("Bloqueado (Limite do Plano)");

    private final String descricao;

    StatusDash(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
