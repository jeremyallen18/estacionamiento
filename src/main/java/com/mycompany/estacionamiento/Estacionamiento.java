package com.mycompany.estacionamiento;

import com.formdev.flatlaf.FlatIntelliJLaf;
import com.mycompany.estacionamiento.ui.LoginFrame;
import javax.swing.*;

public class Estacionamiento {

    public static void main(String[] args) {
        // FlatLaf – look moderno antes de crear cualquier componente Swing
        FlatIntelliJLaf.setup();

        SwingUtilities.invokeLater(() -> {
            if (!ConexionDB.testConnection()) {
                JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos MySQL.\n\n" +
                    "Verifica que:\n" +
                    "  1. MySQL esté ejecutándose en localhost:3306\n" +
                    "  2. La base de datos 'estacionamiento_db' exista\n" +
                    "  3. Las credenciales en src/main/resources/config.properties sean correctas\n\n" +
                    "Ejecuta el script SQL: src/main/resources/sql/database.sql",
                    "Error de Conexión", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginFrame().setVisible(true);
        });
    }
}
