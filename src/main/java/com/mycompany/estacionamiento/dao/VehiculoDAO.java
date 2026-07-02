package com.mycompany.estacionamiento.dao;

import com.mycompany.estacionamiento.ConexionDB;
import com.mycompany.estacionamiento.models.Vehiculo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    public Vehiculo findByPlaca(String placa) {
        String sql = "SELECT id, placa, tipo, marca, modelo, color FROM vehiculos WHERE placa = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, placa.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Inserta si no existe; devuelve el id del vehiculo
    public int guardar(Vehiculo v) {
        Vehiculo existente = findByPlaca(v.getPlaca());
        if (existente != null) return existente.getId();

        String sql = "INSERT INTO vehiculos (placa, tipo, marca, modelo, color) VALUES (?,?,?,?,?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getPlaca().toUpperCase().trim());
            ps.setString(2, v.getTipo());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getModelo());
            ps.setString(5, v.getColor());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<Vehiculo> findAll() {
        List<Vehiculo> list = new ArrayList<>();
        String sql = "SELECT id, placa, tipo, marca, modelo, color FROM vehiculos ORDER BY placa";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Vehiculo mapRow(ResultSet rs) throws SQLException {
        Vehiculo v = new Vehiculo();
        v.setId(rs.getInt("id"));
        v.setPlaca(rs.getString("placa"));
        v.setTipo(rs.getString("tipo"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setColor(rs.getString("color"));
        return v;
    }
}
