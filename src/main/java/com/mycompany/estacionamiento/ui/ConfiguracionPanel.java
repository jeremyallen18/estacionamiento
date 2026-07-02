package com.mycompany.estacionamiento.ui;

import com.mycompany.estacionamiento.dao.EspacioDAO;
import com.mycompany.estacionamiento.dao.TarifaDAO;
import com.mycompany.estacionamiento.dao.UsuarioDAO;
import com.mycompany.estacionamiento.models.Espacio;
import com.mycompany.estacionamiento.models.Tarifa;
import com.mycompany.estacionamiento.models.Usuario;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class ConfiguracionPanel extends JPanel {

    private final TarifaDAO  tarifaDAO  = new TarifaDAO();
    private final EspacioDAO espacioDAO = new EspacioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public ConfiguracionPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(MainFrame.COLOR_BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel titulo = new JLabel("Configuración del Sistema (Admin)");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(MainFrame.COLOR_PRIMARIO);
        add(titulo, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tarifas",   crearTabTarifas());
        tabs.addTab("Espacios",  crearTabEspacios());
        tabs.addTab("Usuarios",  crearTabUsuarios());
        add(tabs, BorderLayout.CENTER);
    }

    // — Tab Tarifas —
    private JPanel crearTabTarifas() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Nombre", "Tipo", "$/Hora", "$ Fracción", "Activo"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c > 0 && c < 5; }
            @Override public Class<?> getColumnClass(int c) { return c == 5 ? Boolean.class : Object.class; }
        };
        JTable tabla = new JTable(model);
        tabla.setRowHeight(26);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);

        cargarTarifas(model);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnGuardar = new JButton("Guardar Cambios");
        btnGuardar.setBackground(MainFrame.COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(e -> guardarTarifas(model));

        JButton btnRecargar = new JButton("Recargar");
        btnRecargar.addActionListener(e -> cargarTarifas(model));

        botones.add(btnGuardar);
        botones.add(btnRecargar);

        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        JLabel nota = new JLabel("  * Edita directamente en la tabla. Haz clic en 'Guardar Cambios' para confirmar.");
        nota.setForeground(Color.GRAY);
        nota.setFont(new Font("SansSerif", Font.PLAIN, 11));
        panel.add(nota, BorderLayout.NORTH);

        return panel;
    }

    private void cargarTarifas(DefaultTableModel model) {
        model.setRowCount(0);
        for (Tarifa t : tarifaDAO.findAll()) {
            model.addRow(new Object[]{
                t.getId(), t.getNombre(), t.getTipoVehiculo(),
                t.getPrecioHora(), t.getPrecioFraccion(), t.isActivo()
            });
        }
    }

    private void guardarTarifas(DefaultTableModel model) {
        int errores = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                Tarifa t = new Tarifa();
                t.setId((int) model.getValueAt(i, 0));
                t.setNombre(model.getValueAt(i, 1).toString());
                t.setTipoVehiculo(model.getValueAt(i, 2).toString());
                t.setPrecioHora(new BigDecimal(model.getValueAt(i, 3).toString()));
                t.setPrecioFraccion(new BigDecimal(model.getValueAt(i, 4).toString()));
                t.setActivo((boolean) model.getValueAt(i, 5));
                if (!tarifaDAO.update(t)) errores++;
            } catch (Exception ex) {
                errores++;
            }
        }
        if (errores == 0) {
            JOptionPane.showMessageDialog(this, "Tarifas guardadas correctamente.", "OK", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, errores + " error(es) al guardar. Verifica los valores.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    // — Tab Espacios —
    private JPanel crearTabEspacios() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Número", "Tipo", "Nivel", "Disponible"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 4 ? Boolean.class : Object.class; }
        };
        JTable tabla = new JTable(model);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));

        cargarEspacios(model);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRecargar = new JButton("Recargar");
        btnRecargar.addActionListener(e -> cargarEspacios(model));

        JButton btnConteo = new JButton("Ver Conteo");
        btnConteo.addActionListener(e -> {
            var c = espacioDAO.getConteos();
            JOptionPane.showMessageDialog(panel,
                "Total:       " + c.get("total") + "\n" +
                "Disponibles: " + c.get("disponibles") + "\n" +
                "Ocupados:    " + c.get("ocupados"),
                "Conteo de Espacios", JOptionPane.INFORMATION_MESSAGE);
        });

        botones.add(btnRecargar);
        botones.add(btnConteo);

        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        panel.add(new JLabel("  Vista de todos los espacios del estacionamiento."), BorderLayout.NORTH);

        return panel;
    }

    private void cargarEspacios(DefaultTableModel model) {
        model.setRowCount(0);
        for (Espacio e : espacioDAO.findAll()) {
            model.addRow(new Object[]{e.getId(), e.getNumero(), e.getTipo(), e.getNivel(), e.isDisponible()});
        }
    }

    // — Tab Usuarios —
    private JPanel crearTabUsuarios() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Username", "Nombre", "Rol", "Activo"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 4 ? Boolean.class : Object.class; }
        };
        JTable tabla = new JTable(model);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));

        cargarUsuarios(model);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRecargar = new JButton("Recargar");
        btnRecargar.addActionListener(e -> cargarUsuarios(model));

        JButton btnNuevo = new JButton("Nuevo Usuario");
        btnNuevo.setBackground(new Color(27, 94, 32));
        btnNuevo.setForeground(Color.WHITE);
        btnNuevo.setFocusPainted(false);
        btnNuevo.addActionListener(e -> dialogoNuevoUsuario(model));

        botones.add(btnNuevo);
        botones.add(btnRecargar);

        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        panel.add(new JLabel("  Gestión de usuarios del sistema."), BorderLayout.NORTH);

        return panel;
    }

    private void cargarUsuarios(DefaultTableModel model) {
        model.setRowCount(0);
        for (Usuario u : usuarioDAO.findAll()) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getNombre(), u.getRol(), u.isActivo()});
        }
    }

    private void dialogoNuevoUsuario(DefaultTableModel model) {
        JTextField fUser = new JTextField(12);
        JPasswordField fPass = new JPasswordField(12);
        JTextField fNombre = new JTextField(18);
        JComboBox<String> fRol = new JComboBox<>(new String[]{"OPERADOR", "ADMIN"});

        JPanel frm = new JPanel(new GridLayout(0, 2, 6, 6));
        frm.add(new JLabel("Username:")); frm.add(fUser);
        frm.add(new JLabel("Contraseña:")); frm.add(fPass);
        frm.add(new JLabel("Nombre completo:")); frm.add(fNombre);
        frm.add(new JLabel("Rol:")); frm.add(fRol);

        int op = JOptionPane.showConfirmDialog(this, frm, "Nuevo Usuario", JOptionPane.OK_CANCEL_OPTION);
        if (op == JOptionPane.OK_OPTION) {
            String u = fUser.getText().trim();
            String p = new String(fPass.getPassword());
            String n = fNombre.getText().trim();
            String r = (String) fRol.getSelectedItem();

            if (u.isEmpty() || p.isEmpty() || n.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (usuarioDAO.save(u, p, n, r)) {
                cargarUsuarios(model);
                JOptionPane.showMessageDialog(this, "Usuario creado correctamente.", "OK", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error al crear el usuario. ¿El username ya existe?", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
