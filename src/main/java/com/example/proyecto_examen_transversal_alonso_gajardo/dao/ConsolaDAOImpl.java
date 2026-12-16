package com.example.proyecto_examen_transversal_alonso_gajardo.dao;

import com.example.proyecto_examen_transversal_alonso_gajardo.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConsolaDAOImpl implements ConsolaDAO {

    @Override
    public boolean insertar(Consola c) throws SQLException {
        String sql = "INSERT INTO consola (codigo, tipo_consola, marca, modelo, anio_fabricacion, " +
                "problema_reportado, estado, consumo_energetico, tipo_almacenamiento, " +
                "voltaje_bateria, tamano_pantalla, rut_propietario) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametrosComunes(ps, c);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Consola> listarTodas() throws SQLException {
        List<Consola> lista = new ArrayList<>();
        String sql = "SELECT c.*, p.nombre_completo, p.telefono " +
                "FROM consola c " +
                "INNER JOIN propietario p ON c.rut_propietario = p.rut " +
                "ORDER BY c.codigo";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    Propietario prop = new Propietario(
                            rs.getString("rut_propietario"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                    String codigo = rs.getString("codigo");
                    String tipo = rs.getString("tipo_consola");
                    String marca = rs.getString("marca");
                    String modelo = rs.getString("modelo");
                    int anio = rs.getInt("anio_fabricacion");
                    String problema = rs.getString("problema_reportado");
                    EstadoReparacion estado = EstadoReparacion.valueOf(rs.getString("estado"));

                    Consola consola;
                    switch (tipo) {
                        case "Sobremesa":
                            consola = new ConsolaSobremesa(
                                    codigo, marca, modelo, anio, problema, estado, prop,
                                    rs.getDouble("consumo_energetico"),
                                    TipoAlmacenamiento.valueOf(rs.getString("tipo_almacenamiento"))
                            );
                            break;
                        case "Portátil":
                            consola = new ConsolaPortatil(
                                    codigo, marca, modelo, anio, problema, estado, prop,
                                    rs.getDouble("voltaje_bateria"),
                                    rs.getDouble("tamano_pantalla")
                            );
                            break;
                        case "Híbrida":
                            consola = new ConsolaHibrida(
                                    codigo, marca, modelo, anio, problema, estado, prop,
                                    rs.getDouble("consumo_energetico"),
                                    rs.getDouble("voltaje_bateria")
                            );
                            break;
                        default:
                            throw new SQLException("Tipo de consola desconocido: " + tipo);
                    }

                    lista.add(consola);
                } catch (ValidacionException e) {
                    throw new SQLException("Error al reconstruir consola desde BD: " + e.getMessage(), e);
                }
            }
        }
        return lista;
    }

    @Override
    public boolean actualizar(Consola c) throws SQLException {
        String sql = "UPDATE consola SET tipo_consola = ?, marca = ?, modelo = ?, anio_fabricacion = ?, " +
                "problema_reportado = ?, estado = ?, consumo_energetico = ?, tipo_almacenamiento = ?, " +
                "voltaje_bateria = ?, tamano_pantalla = ?, rut_propietario = ? " +
                "WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getTipoConsola());
            ps.setString(2, c.getMarca());
            ps.setString(3, c.getModelo());
            ps.setInt(4, c.getAnioFabricacion());
            ps.setString(5, c.getProblemaReportado());
            ps.setString(6, c.getEstado().name());
            asignarAtributosEspecificos(ps, c, 7);
            ps.setString(11, c.getPropietario().getRut());
            ps.setString(12, c.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM consola WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int contarPorPropietario(String rutPropietario) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consola WHERE rut_propietario = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutPropietario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private void asignarParametrosComunes(PreparedStatement ps, Consola c) throws SQLException {
        ps.setString(1, c.getCodigo());
        ps.setString(2, c.getTipoConsola());
        ps.setString(3, c.getMarca());
        ps.setString(4, c.getModelo());
        ps.setInt(5, c.getAnioFabricacion());
        ps.setString(6, c.getProblemaReportado());
        ps.setString(7, c.getEstado().name());
        asignarAtributosEspecificos(ps, c, 8);
        ps.setString(12, c.getPropietario().getRut());
    }

    private void asignarAtributosEspecificos(PreparedStatement ps, Consola c, int inicioIdx) throws SQLException {
        if (c instanceof ConsolaSobremesa) {
            ConsolaSobremesa s = (ConsolaSobremesa) c;
            ps.setDouble(inicioIdx, s.getConsumoEnergetico());
            ps.setString(inicioIdx + 1, s.getTipoAlmacenamiento().name());
            ps.setNull(inicioIdx + 2, Types.DOUBLE);
            ps.setNull(inicioIdx + 3, Types.DOUBLE);
        } else if (c instanceof ConsolaPortatil) {
            ConsolaPortatil p = (ConsolaPortatil) c;
            ps.setNull(inicioIdx, Types.DOUBLE);
            ps.setNull(inicioIdx + 1, Types.VARCHAR);
            ps.setDouble(inicioIdx + 2, p.getVoltajeBateria());
            ps.setDouble(inicioIdx + 3, p.getTamanoPantallaPulgadas());
        } else if (c instanceof ConsolaHibrida) {
            ConsolaHibrida h = (ConsolaHibrida) c;
            ps.setDouble(inicioIdx, h.getConsumoEnergetico());
            ps.setNull(inicioIdx + 1, Types.VARCHAR);
            ps.setDouble(inicioIdx + 2, h.getVoltajeBateria());
            ps.setNull(inicioIdx + 3, Types.DOUBLE);
        }
    }
}


