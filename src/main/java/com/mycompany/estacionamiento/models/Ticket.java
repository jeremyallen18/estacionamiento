package com.mycompany.estacionamiento.models;

import java.sql.Timestamp;

public class Ticket {
    private int id;
    private String numeroTicket;
    private int vehiculoId;
    private int espacioId;
    private int usuarioEntradaId;
    private Integer usuarioSalidaId;
    private Timestamp horaEntrada;
    private Timestamp horaSalida;
    private String estado;

    // Campos derivados de JOINs
    private String placa;
    private String tipoVehiculo;
    private String marcaVehiculo;
    private String colorVehiculo;
    private String espacio;
    private int nivel;
    private String operadorEntrada;
    private long minutosTranscurridos;

    public Ticket() {}

    public int getId()                     { return id; }
    public String getNumeroTicket()        { return numeroTicket; }
    public int getVehiculoId()             { return vehiculoId; }
    public int getEspacioId()              { return espacioId; }
    public int getUsuarioEntradaId()       { return usuarioEntradaId; }
    public Integer getUsuarioSalidaId()    { return usuarioSalidaId; }
    public Timestamp getHoraEntrada()      { return horaEntrada; }
    public Timestamp getHoraSalida()       { return horaSalida; }
    public String getEstado()              { return estado; }
    public String getPlaca()               { return placa; }
    public String getTipoVehiculo()        { return tipoVehiculo; }
    public String getMarcaVehiculo()       { return marcaVehiculo; }
    public String getColorVehiculo()       { return colorVehiculo; }
    public String getEspacio()             { return espacio; }
    public int getNivel()                  { return nivel; }
    public String getOperadorEntrada()     { return operadorEntrada; }
    public long getMinutosTranscurridos()  { return minutosTranscurridos; }

    public void setId(int id)                          { this.id = id; }
    public void setNumeroTicket(String n)              { this.numeroTicket = n; }
    public void setVehiculoId(int v)                   { this.vehiculoId = v; }
    public void setEspacioId(int e)                    { this.espacioId = e; }
    public void setUsuarioEntradaId(int u)             { this.usuarioEntradaId = u; }
    public void setUsuarioSalidaId(Integer u)          { this.usuarioSalidaId = u; }
    public void setHoraEntrada(Timestamp t)            { this.horaEntrada = t; }
    public void setHoraSalida(Timestamp t)             { this.horaSalida = t; }
    public void setEstado(String e)                    { this.estado = e; }
    public void setPlaca(String p)                     { this.placa = p; }
    public void setTipoVehiculo(String t)              { this.tipoVehiculo = t; }
    public void setMarcaVehiculo(String m)             { this.marcaVehiculo = m; }
    public void setColorVehiculo(String c)             { this.colorVehiculo = c; }
    public void setEspacio(String e)                   { this.espacio = e; }
    public void setNivel(int n)                        { this.nivel = n; }
    public void setOperadorEntrada(String o)           { this.operadorEntrada = o; }
    public void setMinutosTranscurridos(long m)        { this.minutosTranscurridos = m; }

    public String getDuracionFormateada() {
        long h = minutosTranscurridos / 60;
        long m = minutosTranscurridos % 60;
        return String.format("%dh %02dmin", h, m);
    }
}
