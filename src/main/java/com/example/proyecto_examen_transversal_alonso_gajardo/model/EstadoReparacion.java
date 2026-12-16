package com.example.proyecto_examen_transversal_alonso_gajardo.model;

public enum EstadoReparacion {
    INGRESADA("Ingresada"),
    EN_DIAGNOSTICO("En diagnóstico"),
    EN_REPARACION("En reparación"),
    LISTA_PARA_RETIRO("Lista para retiro");

    private final String etiqueta;

    EstadoReparacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
