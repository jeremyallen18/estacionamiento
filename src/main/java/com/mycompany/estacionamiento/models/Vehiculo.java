package com.mycompany.estacionamiento.models;

public class Vehiculo {
    private int id;
    private String placa;
    private String tipo;
    private String marca;
    private String modelo;
    private String color;

    public Vehiculo() {}

    public Vehiculo(String placa, String tipo, String marca, String modelo, String color) {
        this.placa  = placa;
        this.tipo   = tipo;
        this.marca  = marca;
        this.modelo = modelo;
        this.color  = color;
    }

    public int getId()        { return id; }
    public String getPlaca()  { return placa; }
    public String getTipo()   { return tipo; }
    public String getMarca()  { return marca; }
    public String getModelo() { return modelo; }
    public String getColor()  { return color; }

    public void setId(int id)           { this.id = id; }
    public void setPlaca(String p)      { this.placa = p; }
    public void setTipo(String t)       { this.tipo = t; }
    public void setMarca(String m)      { this.marca = m; }
    public void setModelo(String m)     { this.modelo = m; }
    public void setColor(String c)      { this.color = c; }

    @Override public String toString() { return placa + " – " + marca + " " + modelo; }
}
