package com.mycompany.estacionamiento.models;

import java.math.BigDecimal;

public class Tarifa {
    private int id;
    private String nombre;
    private String tipoVehiculo;
    private BigDecimal precioHora;
    private BigDecimal precioFraccion;
    private boolean activo;

    public Tarifa() {}

    public int getId()                      { return id; }
    public String getNombre()               { return nombre; }
    public String getTipoVehiculo()         { return tipoVehiculo; }
    public BigDecimal getPrecioHora()       { return precioHora; }
    public BigDecimal getPrecioFraccion()   { return precioFraccion; }
    public boolean isActivo()               { return activo; }

    public void setId(int id)                       { this.id = id; }
    public void setNombre(String n)                 { this.nombre = n; }
    public void setTipoVehiculo(String t)           { this.tipoVehiculo = t; }
    public void setPrecioHora(BigDecimal p)         { this.precioHora = p; }
    public void setPrecioFraccion(BigDecimal p)     { this.precioFraccion = p; }
    public void setActivo(boolean a)                { this.activo = a; }

    @Override public String toString() { return nombre + " ($" + precioHora + "/hr)"; }
}
