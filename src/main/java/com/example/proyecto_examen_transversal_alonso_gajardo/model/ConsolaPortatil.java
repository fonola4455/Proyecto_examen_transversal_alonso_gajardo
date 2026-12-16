package com.example.proyecto_examen_transversal_alonso_gajardo.model;

public class ConsolaPortatil extends Consola {
    private double voltajeBateria;
    private double tamanoPantallaPulgadas;

    public ConsolaPortatil() {
        super();
    }

    public ConsolaPortatil(String codigo, String marca, String modelo, int anioFabricacion,
                           String problemaReportado, EstadoReparacion estado, Propietario propietario,
                           double voltajeBateria, double tamanoPantallaPulgadas) throws ValidacionException {
        super(codigo, marca, modelo, anioFabricacion, problemaReportado, estado, propietario);
        setVoltajeBateria(voltajeBateria);
        setTamanoPantallaPulgadas(tamanoPantallaPulgadas);
    }

    @Override
    public double calcularCostoEstimado() {
        double base = 30000;
        if (tamanoPantallaPulgadas > 6.0) {
            base += 8000;
        }
        return base;
    }

    @Override
    public int calcularDiasGarantia() {
        return 45;
    }

    @Override
    public String getTipoConsola() {
        return "Portátil";
    }

    public double getVoltajeBateria() {
        return voltajeBateria;
    }

    public void setVoltajeBateria(double voltajeBateria) throws ValidacionException {
        if (voltajeBateria < 3.7 || voltajeBateria > 12.0) {
            throw new ValidacionException("El voltaje de batería portátil debe estar entre 3.7V y 12.0V.");
        }
        this.voltajeBateria = voltajeBateria;
    }

    public double getTamanoPantallaPulgadas() {
        return tamanoPantallaPulgadas;
    }

    public void setTamanoPantallaPulgadas(double tamanoPantallaPulgadas) throws ValidacionException {
        if (tamanoPantallaPulgadas < 3.0 || tamanoPantallaPulgadas > 8.5) {
            throw new ValidacionException("El tamaño de pantalla debe estar entre 3.0 y 8.5 pulgadas.");
        }
        this.tamanoPantallaPulgadas = tamanoPantallaPulgadas;
    }
}

