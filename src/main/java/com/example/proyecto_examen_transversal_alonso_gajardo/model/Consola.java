package com.example.proyecto_examen_transversal_alonso_gajardo.model;

public abstract class Consola implements Garantizable {
    private String codigo;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private String problemaReportado;
    private EstadoReparacion estado;
    private Propietario propietario;

    public Consola() {
        this.estado = EstadoReparacion.INGRESADA;
    }

    public Consola(String codigo, String marca, String modelo, int anioFabricacion,
                   String problemaReportado, EstadoReparacion estado, Propietario propietario) throws ValidacionException {
        setCodigo(codigo);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setProblemaReportado(problemaReportado);
        setEstado(estado != null ? estado : EstadoReparacion.INGRESADA);
        setPropietario(propietario);
    }

    public abstract double calcularCostoEstimado();

    public abstract String getTipoConsola();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.matches("[1-9]{6}")) {
            throw new ValidacionException("El código debe tener 6 dígitos numéricos entre 1 y 9 (sin ceros).");
        }
        this.codigo = codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) throws ValidacionException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new ValidacionException("La marca de la consola es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) throws ValidacionException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo de la consola es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) throws ValidacionException {
        if (anioFabricacion < 1993 || anioFabricacion > 2026) {
            throw new ValidacionException("El año de fabricación debe estar entre 1993 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public String getProblemaReportado() {
        return problemaReportado;
    }

    public void setProblemaReportado(String problemaReportado) throws ValidacionException {
        if (problemaReportado == null || problemaReportado.trim().isEmpty()) {
            throw new ValidacionException("Debe ingresar el problema reportado tras la revisión.");
        }
        this.problemaReportado = problemaReportado.trim();
    }

    public EstadoReparacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoReparacion estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El estado de reparación es obligatorio.");
        }
        this.estado = estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

     public void setPropietario(Propietario propietario) throws ValidacionException {
        if (propietario == null) {
            throw new ValidacionException("Toda consola debe estar asociada a un propietario.");
        }
        this.propietario = propietario;
    }
}
