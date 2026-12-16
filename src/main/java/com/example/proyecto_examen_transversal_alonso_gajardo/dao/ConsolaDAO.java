package com.example.proyecto_examen_transversal_alonso_gajardo.dao;

import com.example.proyecto_examen_transversal_alonso_gajardo.model.Consola;
import java.sql.SQLException;
import java.util.List;

public interface ConsolaDAO {
    boolean insertar(Consola consola) throws SQLException;
    List<Consola> listarTodas() throws SQLException;
    boolean actualizar(Consola consola) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
    int contarPorPropietario(String rutPropietario) throws SQLException;
}
