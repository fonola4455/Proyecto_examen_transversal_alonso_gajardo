package com.example.proyecto_examen_transversal_alonso_gajardo.model;

public class ConsolaSobremesa extends Consola {
    private double consumoEnergetico;
    private TipoAlmacenamiento tipoAlmacenamiento;

    public ConsolaSobremesa() {
        super();
    }

    public ConsolaSobremesa(String codigo, String marca, String modelo, int anioFabricacion,
                            String problemaReportado, EstadoReparacion estado, Propietario propietario,
                            double consumoEnergetico, TipoAlmacenamiento tipoAlmacenamiento) throws ValidacionException {
        super(codigo, marca, modelo, anioFabricacion, problemaReportado, estado, propietario);
        setConsumoEnergetico(consumoEnergetico);
        setTipoAlmacenamiento(tipoAlmacenamiento);
    }

    @Override
    public double calcularCostoEstimado() {
        double base = 50000;
        if (tipoAlmacenamiento == TipoAlmacenamiento.SSD) {
            base += 10000;
        }
        return base;
    }

    @Override
    public int calcularDiasGarantia() {
        return 90;
    }

    @Override
    public String getTipoConsola() {
        return "Sobremesa";
    }

    public double getConsumoEnergetico() {
        return consumoEnergetico;
    }

    public void setConsumoEnergetico(double consumoEnergetico) throws ValidacionException {
        if (consumoEnergetico < 50 || consumoEnergetico > 400) {
            throw new ValidacionException("El consumo energético de sobremesa debe estar entre 50W y 400W.");
        }
        this.consumoEnergetico = consumoEnergetico;
    }

    public TipoAlmacenamiento getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(TipoAlmacenamiento tipoAlmacenamiento) throws ValidacionException {
        if (tipoAlmacenamiento == null) {
            throw new ValidacionException("Debe seleccionar el tipo de almacenamiento (HDD o SSD).");
        }
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }
}
