package com.example.proyecto_examen_transversal_alonso_gajardo.dao;

import com.example.proyecto_examen_transversal_alonso_gajardo.model.Propietario;
import com.example.proyecto_examen_transversal_alonso_gajardo.model.ValidacionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PropietarioDAOImpl implements PropietarioDAO {

    @Override
    public boolean insertar(Propietario p) throws SQLException {
        String sql = "INSERT INTO propietario (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombreCompleto());
            ps.setString(3, p.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Propietario buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM propietario WHERE rut = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try {
                        return new Propietario(
                                rs.getString("rut"),
                                rs.getString("nombre_completo"),
                                rs.getString("telefono")
                        );
                    } catch (ValidacionException e) {
                        throw new SQLException("Datos corruptos en BD: " + e.getMessage(), e);
                    }
                }
            }
        }
        return null;
    }

    @Override
    public List<Propietario> listarTodos() throws SQLException {
        List<Propietario> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM propietario ORDER BY nombre_completo";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    lista.add(new Propietario(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    ));
                } catch (ValidacionException e) {
                    throw new SQLException("Datos corruptos en BD: " + e.getMessage(), e);
                }
            }
        }
        return lista;
    }

    @Override
    public boolean actualizar(Propietario p) throws SQLException {
        String sql = "UPDATE propietario SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombreCompleto());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getRut());
            return ps.executeUpdate() > 0;
        }
    }
}
