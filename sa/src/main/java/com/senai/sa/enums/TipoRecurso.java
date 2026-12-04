package com.senai.sa.enums;



public enum TipoRecurso {
    ESPACO("Espaço"),
    EQUIPAMENTO("Equipamento");

    private final String rotulo;

    TipoRecurso(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
