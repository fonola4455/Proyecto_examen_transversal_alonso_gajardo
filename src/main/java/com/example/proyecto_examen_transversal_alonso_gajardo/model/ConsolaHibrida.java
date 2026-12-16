package com.example.proyecto_examen_transversal_alonso_gajardo.model;

public class ConsolaHibrida extends Consola {
    private double consumoEnergetico;
    private double voltajeBateria;

    public ConsolaHibrida() {
        super();
    }

    public ConsolaHibrida(String codigo, String marca, String modelo, int anioFabricacion,
                          String problemaReportado, EstadoReparacion estado, Propietario propietario,
                          double consumoEnergetico, double voltajeBateria) throws ValidacionException {
        super(codigo, marca, modelo, anioFabricacion, problemaReportado, estado, propietario);
        setConsumoEnergetico(consumoEnergetico);
        setVoltajeBateria(voltajeBateria);
    }

    @Override
    public double calcularCostoEstimado() {
        double base = 60000;
        if (consumoEnergetico > 60.0) {
            base += 12000;
        }
        return base;
    }

    @Override
    public int calcularDiasGarantia() {
        return 60;
    }

    @Override
    public String getTipoConsola() {
        return "Híbrida";
    }

    public double getConsumoEnergetico() {
        return consumoEnergetico;
    }

    public void setConsumoEnergetico(double consumoEnergetico) throws ValidacionException {
        if (consumoEnergetico < 15.0 || consumoEnergetico > 100.0) {
            throw new ValidacionException("El consumo energético de consola híbrida debe estar entre 15W y 100W.");
        }
        this.consumoEnergetico = consumoEnergetico;
    }

    public double getVoltajeBateria() {
        return voltajeBateria;
    }

    public void setVoltajeBateria(double voltajeBateria) throws ValidacionException {
        if (voltajeBateria < 3.7 || voltajeBateria > 15.0) {
            throw new ValidacionException("El voltaje de batería de consola híbrida debe estar entre 3.7V y 15.0V.");
        }
        this.voltajeBateria = voltajeBateria;
    }
}
