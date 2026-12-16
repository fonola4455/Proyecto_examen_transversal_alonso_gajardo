package com.example.proyecto_examen_transversal_alonso_gajardo.dao;

import com.example.proyecto_examen_transversal_alonso_gajardo.model.Propietario;
import java.sql.SQLException;
import java.util.List;

public interface PropietarioDAO {
    boolean insertar(Propietario propietario) throws SQLException;
    Propietario buscarPorRut(String rut) throws SQLException;
    List<Propietario> listarTodos() throws SQLException;
    boolean actualizar(Propietario propietario) throws SQLException;
}
