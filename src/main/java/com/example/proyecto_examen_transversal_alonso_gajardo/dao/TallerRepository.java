package com.example.proyecto_examen_transversal_alonso_gajardo.dao;

import com.example.proyecto_examen_transversal_alonso_gajardo.model.Consola;
import com.example.proyecto_examen_transversal_alonso_gajardo.model.Propietario;
import com.example.proyecto_examen_transversal_alonso_gajardo.model.ValidacionException;

import java.sql.SQLException;
import java.util.List;

public class TallerRepository {
    private final PropietarioDAO propietarioDAO;
    private final ConsolaDAO consolaDAO;

    public TallerRepository() {
        this.propietarioDAO = new PropietarioDAOImpl();
        this.consolaDAO = new ConsolaDAOImpl();
    }

    public void registrarConsola(Consola consola) throws SQLException, ValidacionException {
        Propietario prop = consola.getPropietario();
        Propietario existente = propietarioDAO.buscarPorRut(prop.getRut());

        if (existente == null) {
            propietarioDAO.insertar(prop);
        } else {
            propietarioDAO.actualizar(prop);
        }

        int cantidadActual = consolaDAO.contarPorPropietario(prop.getRut());
        if (cantidadActual >= 3) {
            throw new ValidacionException("El propietario ya alcanzó el límite máximo de 3 consolas registradas.");
        }

        consolaDAO.insertar(consola);
    }

    public void actualizarConsola(Consola consola) throws SQLException {
        propietarioDAO.actualizar(consola.getPropietario());
        consolaDAO.actualizar(consola);
    }

    public void eliminarConsola(String codigo) throws SQLException {
        consolaDAO.eliminar(codigo);
    }

    public List<Consola> obtenerTodasLasConsolas() throws SQLException {
        return consolaDAO.listarTodas();
    }

    public List<Propietario> obtenerTodosLosPropietarios() throws SQLException {
        return propietarioDAO.listarTodos();
    }

    public double calcularValorFinalConDescuento(Consola consola, List<Consola> todas) {
        long cantidadDelMismoDueno = todas.stream()
                .filter(c -> c.getPropietario().getRut().equalsIgnoreCase(consola.getPropietario().getRut()))
                .count();
        double costoBase = consola.calcularCostoEstimado();
        return cantidadDelMismoDueno >= 3 ? costoBase * 0.90 : costoBase;
    }
}
