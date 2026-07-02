package com.mycompany.estacionamiento.dao;

import com.mycompany.estacionamiento.ConexionDB;
import com.mycompany.estacionamiento.models.Ticket;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {

    private static final String SELECT_COMPLETO = """
            SELECT t.id, t.numero_ticket, t.vehiculo_id, t.espacio_id, t.usuario_entrada_id,
                   t.hora_entrada, t.estado,
                   v.placa, v.tipo, v.marca, v.color,
                   e.numero AS espacio, e.nivel,
                   u.nombre AS operador_entrada,
                   TIMESTAMPDIFF(MINUTE, t.hora_entrada, NOW()) AS minutos
            FROM tickets t
            JOIN vehiculos v ON t.vehiculo_id = v.id
            JOIN espacios  e ON t.espacio_id  = e.id
            JOIN usuarios  u ON t.usuario_entrada_id = u.id
            """;

    public int guardar(Ticket t) {
        String sql = """
            INSERT INTO tickets (numero_ticket, vehiculo_id, espacio_id, usuario_entrada_id, hora_entrada, estado)
            VALUES (?, ?, ?, ?, NOW(), 'ACTIVO')
            """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNumeroTicket());
            ps.setInt(2, t.getVehiculoId());
            ps.setInt(3, t.getEspacioId());
            ps.setInt(4, t.getUsuarioEntradaId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public Ticket findActivoPorPlaca(String placa) {
        String sql = SELECT_COMPLETO + " WHERE v.placa = ? AND t.estado = 'ACTIVO' ORDER BY t.hora_entrada DESC LIMIT 1";
        return queryOne(sql, placa.toUpperCase().trim());
    }

    public Ticket findActivoPorNumero(String numero) {
        String sql = SELECT_COMPLETO + " WHERE t.numero_ticket = ? AND t.estado = 'ACTIVO'";
        return queryOne(sql, numero.trim());
    }

    public List<Ticket> findActivos() {
        List<Ticket> list = new ArrayList<>();
        String sql = SELECT_COMPLETO + " WHERE t.estado = 'ACTIVO' ORDER BY t.hora_entrada DESC";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean cerrar(int ticketId, int usuarioSalidaId) {
        String sql = "UPDATE tickets SET estado='PAGADO', usuario_salida_id=?, hora_salida=NOW() WHERE id=?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioSalidaId);
            ps.setInt(2, ticketId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countActivos() {
        String sql = "SELECT COUNT(*) FROM tickets WHERE estado = 'ACTIVO'";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public String generarNumeroTicket() {
        String fecha = LocalDate.now().toString().replace("-", "");
        String sql = "SELECT COUNT(*) + 1 AS seq FROM tickets WHERE DATE(hora_entrada) = CURDATE()";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return String.format("EST-%s-%05d", fecha, rs.getInt("seq"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "EST-" + fecha + "-00001";
    }

    private Ticket queryOne(String sql, String param) {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        Ticket t = new Ticket();
        t.setId(rs.getInt("id"));
        t.setNumeroTicket(rs.getString("numero_ticket"));
        t.setVehiculoId(rs.getInt("vehiculo_id"));
        t.setEspacioId(rs.getInt("espacio_id"));
        t.setUsuarioEntradaId(rs.getInt("usuario_entrada_id"));
        t.setHoraEntrada(rs.getTimestamp("hora_entrada"));
        t.setEstado(rs.getString("estado"));
        t.setPlaca(rs.getString("placa"));
        t.setTipoVehiculo(rs.getString("tipo"));
        t.setMarcaVehiculo(rs.getString("marca"));
        t.setColorVehiculo(rs.getString("color"));
        t.setEspacio(rs.getString("espacio"));
        t.setNivel(rs.getInt("nivel"));
        t.setOperadorEntrada(rs.getString("operador_entrada"));
        t.setMinutosTranscurridos(rs.getLong("minutos"));
        return t;
    }
}
