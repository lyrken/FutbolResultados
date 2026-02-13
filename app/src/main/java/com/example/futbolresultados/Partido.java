package com.example.futbolresultados;

public class Partido {
    public String id;
    public String resultadoTexto; // ej: "Ganador: Barcelona" o "Empate"

    public Partido() {
        //constructor vacio para Firebase
    }

    public Partido(String id, String resultadoTexto) {
        this.id = id;
        this.resultadoTexto = resultadoTexto;
    }

    @Override
    public String toString() {
        return resultadoTexto;
    }
}
