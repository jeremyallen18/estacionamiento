package com.mycompany.estacionamiento.dao;

import com.mycompany.estacionamiento.ConexionDB;
import com.mycompany.estacionamiento.models.Pago;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {

    public boolean guardar(Pago p) {
        String sql = "INSERT INTO pagos (ticket_id, tarifa_id, horas, monto, metodo_pago) VALUES (?,?,?,?,?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getTicketId());
            ps.setInt(2, p.getTarifaId());
            ps.setBigDecimal(3, p.getHoras());
            ps.setBigDecimal(4, p.getMonto());
            ps.setString(5, p.getMetodoPago());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public BigDecimal getIngresosHoy() {
        String sql = "SELECT COALESCE(SUM(monto), 0) FROM pagos WHERE DATE(fecha_pago) = CURDATE()";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    public int getVehiculosHoy() {
        String sql = "SELECT COUNT(*) FROM pagos WHERE DATE(fecha_pago) = CURDATE()";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Resumen diario entre dos fechas (YYYY-MM-DD)
    public List<Pago> getResumenRango(String inicio, String fin) {
        List<Pago> list = new ArrayList<>();
        String sql = """
            SELECT DATE(p.fecha_pago) AS fecha,
                   COUNT(p.id)          AS total_vehiculos,
                   SUM(p.monto)         AS total_ingresos,
                   ROUND(AVG(p.horas), 2) AS promedio_horas
            FROM pagos p
            WHERE DATE(p.fecha_pago) BETWEEN ? AND ?
            GROUP BY DATE(p.fecha_pago)
            ORDER BY fecha DESC
            """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inicio);
            ps.setString(2, fin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pago p = new Pago();
                    p.setFecha(rs.getString("fecha"));
                    p.setTotalVehiculos(rs.getInt("total_vehiculos"));
                    p.setTotalIngresos(rs.getBigDecimal("total_ingresos"));
                    p.setPromedioHoras(rs.getBigDecimal("promedio_horas"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Detalle completo de cada pago entre dos fechas
    public List<Object[]> getDetalle(String inicio, String fin) {
        List<Object[]> list = new ArrayList<>();
        String sql = """
            SELECT p.fecha_pago, t.numero_ticket, v.placa, v.tipo,
                   ta.nombre AS tarifa, p.horas, p.monto, p.metodo_pago
            FROM pagos p
            JOIN tickets  t  ON p.ticket_id = t.id
            JOIN vehiculos v ON t.vehiculo_id = v.id
            JOIN tarifas  ta ON p.tarifa_id  = ta.id
            WHERE DATE(p.fecha_pago) BETWEEN ? AND ?
            ORDER BY p.fecha_pago DESC
            """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inicio);
            ps.setString(2, fin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getTimestamp("fecha_pago"),
                        rs.getString("numero_ticket"),
                        rs.getString("placa"),
                        rs.getString("tipo"),
                        rs.getString("tarifa"),
                        rs.getBigDecimal("horas"),
                        rs.getBigDecimal("monto"),
                        rs.getString("metodo_pago")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
