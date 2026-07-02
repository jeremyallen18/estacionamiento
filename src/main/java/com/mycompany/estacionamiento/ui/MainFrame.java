package com.mycompany.estacionamiento.ui;

import com.mycompany.estacionamiento.models.Usuario;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {

    private final Usuario usuarioActual;

    // Colores globales reutilizables
    public static final Color COLOR_PRIMARIO   = new Color(26, 35, 126);
    public static final Color COLOR_SIDEBAR    = new Color(38, 50, 56);
    public static final Color COLOR_DISPONIBLE = new Color(76, 175, 80);
    public static final Color COLOR_OCUPADO    = new Color(229, 57, 53);
    public static final Color COLOR_BG         = new Color(245, 245, 245);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenido = new JPanel(cardLayout);

    private DashboardPanel dashboardPanel;

    public MainFrame(Usuario usuario) {
        this.usuarioActual = usuario;
        setTitle("Sistema de Control de Estacionamiento");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        add(crearHeader(), BorderLayout.NORTH);
        add(crearSidebar(), BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);

        // Registrar paneles
        dashboardPanel = new DashboardPanel();
        contenido.add(dashboardPanel, "dashboard");
        contenido.add(new EntradaVehiculoPanel(usuarioActual, this), "entrada");
        contenido.add(new SalidaVehiculoPanel(usuarioActual, this), "salida");
        contenido.add(new ReportesPanel(), "reportes");

        if (usuarioActual.isAdmin()) {
            contenido.add(new ConfiguracionPanel(), "configuracion");
        }

        mostrarPanel("dashboard");
    }

    // — Encabezado —
    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_PRIMARIO);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));
        header.setPreferredSize(new Dimension(0, 56));

        JLabel lblTitulo = new JLabel("SISTEMA DE CONTROL DE ESTACIONAMIENTO");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitulo.setForeground(Color.WHITE);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        JLabel lblUsuario = new JLabel("Usuario: " + usuarioActual.getNombre() + "  |  " + usuarioActual.getRol());
        lblUsuario.setForeground(new Color(200, 210, 255));
        lblUsuario.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(183, 28, 28));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnLogout.addActionListener(e -> cerrarSesion());

        rightPanel.add(lblUsuario);
        rightPanel.add(btnLogout);

        header.add(lblTitulo, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    // — Barra lateral de navegación —
    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COLOR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBorder(new EmptyBorder(12, 0, 12, 0));

        sidebar.add(navBtn("Dashboard",    "dashboard",     "📊"));
        sidebar.add(navBtn("Entrada",      "entrada",       "🚗"));
        sidebar.add(navBtn("Salida / Pago","salida",        "💳"));
        sidebar.add(navBtn("Reportes",     "reportes",      "📋"));

        if (usuarioActual.isAdmin()) {
            sidebar.add(Box.createVerticalStrut(20));
            JLabel sep = new JLabel("  ADMINISTRACIÓN", SwingConstants.LEFT);
            sep.setForeground(new Color(120, 130, 140));
            sep.setFont(new Font("SansSerif", Font.PLAIN, 10));
            sep.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(sep);
            sidebar.add(navBtn("Configuración", "configuracion", "⚙"));
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton navBtn(String texto, String panel, String icono) {
        JButton btn = new JButton(icono + "  " + texto);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(180, 44));
        btn.setPreferredSize(new Dimension(180, 44));
        btn.setBackground(COLOR_SIDEBAR);
        btn.setForeground(new Color(220, 230, 240));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 16, 0, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(55, 71, 79));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(COLOR_SIDEBAR);
            }
        });

        btn.addActionListener(e -> mostrarPanel(panel));
        return btn;
    }

    public void mostrarPanel(String nombre) {
        cardLayout.show(contenido, nombre);
        if ("dashboard".equals(nombre)) dashboardPanel.actualizar();
    }

    public void refrescarDashboard() {
        dashboardPanel.actualizar();
    }

    private void cerrarSesion() {
        int op = JOptionPane.showConfirmDialog(this,
            "¿Cerrar sesión?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}
