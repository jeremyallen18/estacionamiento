package com.mycompany.estacionamiento.models;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Pago {
    private int id;
    private int ticketId;
    private int tarifaId;
    private BigDecimal horas;
    private BigDecimal monto;
    private String metodoPago;
    private Timestamp fechaPago;

    // Campos para reportes agregados
    private String fecha;
    private int totalVehiculos;
    private BigDecimal totalIngresos;
    private BigDecimal promedioHoras;

    public Pago() {}

    public int getId()                   { return id; }
    public int getTicketId()             { return ticketId; }
    public int getTarifaId()             { return tarifaId; }
    public BigDecimal getHoras()         { return horas; }
    public BigDecimal getMonto()         { return monto; }
    public String getMetodoPago()        { return metodoPago; }
    public Timestamp getFechaPago()      { return fechaPago; }
    public String getFecha()             { return fecha; }
    public int getTotalVehiculos()       { return totalVehiculos; }
    public BigDecimal getTotalIngresos() { return totalIngresos; }
    public BigDecimal getPromedioHoras() { return promedioHoras; }

    public void setId(int id)                        { this.id = id; }
    public void setTicketId(int t)                   { this.ticketId = t; }
    public void setTarifaId(int t)                   { this.tarifaId = t; }
    public void setHoras(BigDecimal h)               { this.horas = h; }
    public void setMonto(BigDecimal m)               { this.monto = m; }
    public void setMetodoPago(String m)              { this.metodoPago = m; }
    public void setFechaPago(Timestamp t)            { this.fechaPago = t; }
    public void setFecha(String f)                   { this.fecha = f; }
    public void setTotalVehiculos(int t)             { this.totalVehiculos = t; }
    public void setTotalIngresos(BigDecimal t)       { this.totalIngresos = t; }
    public void setPromedioHoras(BigDecimal p)       { this.promedioHoras = p; }
}
