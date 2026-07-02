package com.mycompany.estacionamiento.dao;

import com.mycompany.estacionamiento.ConexionDB;
import com.mycompany.estacionamiento.models.Tarifa;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarifaDAO {

    public Tarifa findByTipo(String tipo) {
        String sql = """
            SELECT id, nombre, tipo_vehiculo, precio_hora, precio_fraccion, activo
            FROM tarifas
            WHERE tipo_vehiculo = ? AND activo = 1
            LIMIT 1
            """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Tarifa> findAll() {
        List<Tarifa> list = new ArrayList<>();
        String sql = "SELECT id, nombre, tipo_vehiculo, precio_hora, precio_fraccion, activo FROM tarifas ORDER BY tipo_vehiculo";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Tarifa t) {
        String sql = "UPDATE tarifas SET nombre=?, precio_hora=?, precio_fraccion=?, activo=? WHERE id=?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNombre());
            ps.setBigDecimal(2, t.getPrecioHora());
            ps.setBigDecimal(3, t.getPrecioFraccion());
            ps.setBoolean(4, t.isActivo());
            ps.setInt(5, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Tarifa mapRow(ResultSet rs) throws SQLException {
        Tarifa t = new Tarifa();
        t.setId(rs.getInt("id"));
        t.setNombre(rs.getString("nombre"));
        t.setTipoVehiculo(rs.getString("tipo_vehiculo"));
        t.setPrecioHora(rs.getBigDecimal("precio_hora"));
        t.setPrecioFraccion(rs.getBigDecimal("precio_fraccion"));
        t.setActivo(rs.getBoolean("activo"));
        return t;
    }
}
