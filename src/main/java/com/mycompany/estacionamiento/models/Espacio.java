package com.mycompany.estacionamiento.models;

public class Espacio {
    private int id;
    private String numero;
    private String tipo;
    private boolean disponible;
    private int nivel;

    public Espacio() {}

    public int getId()            { return id; }
    public String getNumero()     { return numero; }
    public String getTipo()       { return tipo; }
    public boolean isDisponible() { return disponible; }
    public int getNivel()         { return nivel; }

    public void setId(int id)             { this.id = id; }
    public void setNumero(String n)       { this.numero = n; }
    public void setTipo(String t)         { this.tipo = t; }
    public void setDisponible(boolean d)  { this.disponible = d; }
    public void setNivel(int n)           { this.nivel = n; }

    @Override public String toString() { return numero + " (Nivel " + nivel + ")"; }
}
