package com.mycompany.estacionamiento.models;

public class Usuario {
    private int id;
    private String username;
    private String nombre;
    private String rol;
    private boolean activo;

    public Usuario() {}

    public int getId()           { return id; }
    public String getUsername()  { return username; }
    public String getNombre()    { return nombre; }
    public String getRol()       { return rol; }
    public boolean isActivo()    { return activo; }

    public void setId(int id)               { this.id = id; }
    public void setUsername(String u)       { this.username = u; }
    public void setNombre(String n)         { this.nombre = n; }
    public void setRol(String r)            { this.rol = r; }
    public void setActivo(boolean a)        { this.activo = a; }

    public boolean isAdmin() { return "ADMIN".equals(rol); }

    @Override public String toString() { return nombre + " (" + rol + ")"; }
}
