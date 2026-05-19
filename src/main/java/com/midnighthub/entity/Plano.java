package com.midnighthub.entity;

public enum Plano {
    STANDARD("Standard"),
    PRO("Pro"),
    PRO_PLUS("Pro+");

    private final String nome;

    Plano(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
