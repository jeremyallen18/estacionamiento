package com.mycompany.estacionamiento.dao;

import com.mycompany.estacionamiento.ConexionDB;
import com.mycompany.estacionamiento.models.Espacio;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EspacioDAO {

    public List<Espacio> findDisponibles(String tipo) {
        List<Espacio> list = new ArrayList<>();
        String sql = """
            SELECT id, numero, tipo, disponible, nivel
            FROM espacios
            WHERE disponible = 1 AND tipo = ?
            ORDER BY nivel, numero
            """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Espacio> findAll() {
        List<Espacio> list = new ArrayList<>();
        String sql = "SELECT id, numero, tipo, disponible, nivel FROM espacios ORDER BY tipo, nivel, numero";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean setDisponible(int id, boolean disponible) {
        String sql = "UPDATE espacios SET disponible = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, disponible);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Devuelve total, disponibles y ocupados
    public Map<String, Integer> getConteos() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT COUNT(*) AS total, SUM(disponible) AS disponibles FROM espacios";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int total = rs.getInt("total");
                int disponibles = rs.getInt("disponibles");
                map.put("total",       total);
                map.put("disponibles", disponibles);
                map.put("ocupados",    total - disponibles);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    private Espacio mapRow(ResultSet rs) throws SQLException {
        Espacio e = new Espacio();
        e.setId(rs.getInt("id"));
        e.setNumero(rs.getString("numero"));
        e.setTipo(rs.getString("tipo"));
        e.setDisponible(rs.getBoolean("disponible"));
        e.setNivel(rs.getInt("nivel"));
        return e;
    }
}
