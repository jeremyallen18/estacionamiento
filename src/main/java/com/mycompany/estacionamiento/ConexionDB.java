package com.mycompany.estacionamiento;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionDB {

    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream is = ConexionDB.class.getResourceAsStream("/config.properties")) {
            Properties props = new Properties();
            props.load(is);
            url      = props.getProperty("db.url");
            user     = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException | NullPointerException e) {
            url      = "jdbc:mysql://localhost:3306/estacionamiento_db?useSSL=false&serverTimezone=America/Mexico_City&allowPublicKeyRetrieval=true";
            user     = "root";
            password = "12345678";
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static boolean testConnection() {
        try (Connection c = getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
