package com.mycompany.estacionamiento.ui;

import com.mycompany.estacionamiento.dao.EspacioDAO;
import com.mycompany.estacionamiento.dao.TicketDAO;
import com.mycompany.estacionamiento.dao.VehiculoDAO;
import com.mycompany.estacionamiento.models.Espacio;
import com.mycompany.estacionamiento.models.Ticket;
import com.mycompany.estacionamiento.models.Usuario;
import com.mycompany.estacionamiento.models.Vehiculo;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class EntradaVehiculoPanel extends JPanel {

    private final Usuario usuarioActual;
    private final MainFrame mainFrame;

    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final EspacioDAO  espacioDAO  = new EspacioDAO();
    private final TicketDAO   ticketDAO   = new TicketDAO();

    // Campos del formulario
    private JTextField txtPlaca, txtMarca, txtModelo, txtColor;
    private JComboBox<String>  cmbTipo;
    private JComboBox<Espacio> cmbEspacio;
    private JLabel lblEspaciosDisponibles;

    // Banner de estado
    private JPanel  pnlBanner;
    private JLabel  lblBanner;

    public EntradaVehiculoPanel(Usuario usuario, MainFrame frame) {
        this.usuarioActual = usuario;
        this.mainFrame     = frame;
        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.COLOR_BG);
        buildUI();
    }

    // ── Construcción principal ──────────────────────────────────────────────

    private void buildUI() {
        add(crearEncabezado(),  BorderLayout.NORTH);
        add(crearCuerpo(),      BorderLayout.CENTER);
    }

    // ── Encabezado (título + banner de estado) ──────────────────────────────

    private JPanel crearEncabezado() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(28, 28, 0, 28));

        // Título
        JLabel titulo = new JLabel("Registro de Entrada");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(MainFrame.COLOR_PRIMARIO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Busca el vehículo por placa o ingresa uno nuevo y asigna un espacio disponible.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(110, 110, 110));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Banner de estado (oculto por defecto)
        pnlBanner = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        pnlBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pnlBanner.setVisible(false);
        lblBanner = new JLabel();
        lblBanner.setFont(new Font("SansSerif", Font.BOLD, 12));
        pnlBanner.add(lblBanner);

        wrap.add(titulo);
        wrap.add(Box.createVerticalStrut(4));
        wrap.add(sub);
        wrap.add(Box.createVerticalStrut(16));
        wrap.add(pnlBanner);
        wrap.add(Box.createVerticalStrut(4));
        return wrap;
    }

    // ── Cuerpo: dos tarjetas + botón ────────────────────────────────────────

    private JPanel crearCuerpo() {
        JPanel wrap = new JPanel(new BorderLayout(0, 16));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(12, 28, 28, 28));

        // Dos tarjetas lado a lado
        JPanel tarjetas = new JPanel(new GridLayout(1, 2, 20, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjetaVehiculo());
        tarjetas.add(tarjetaEspacio());

        // Botón de acción
        JPanel footer = crearFooter();

        wrap.add(tarjetas, BorderLayout.CENTER);
        wrap.add(footer,   BorderLayout.SOUTH);
        return wrap;
    }

    // ── Tarjeta izquierda: datos del vehículo ───────────────────────────────

    private JPanel tarjetaVehiculo() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 225), 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));

        // — Paso 1 —
        card.add(paso("1", "Buscar vehículo por placa"));
        card.add(Box.createVerticalStrut(12));

        // Placa + botón en una fila
        JPanel filaBuscar = new JPanel(new BorderLayout(8, 0));
        filaBuscar.setOpaque(false);
        filaBuscar.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaBuscar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        txtPlaca = new JTextField();
        txtPlaca.setFont(new Font("SansSerif", Font.BOLD, 16));
        txtPlaca.setToolTipText("Ej: ABC-123 o AB123C");
        txtPlaca.addActionListener(e -> buscarVehiculo());
        estilizarCampo(txtPlaca);

        JButton btnBuscar = boton("Buscar", MainFrame.COLOR_PRIMARIO);
        btnBuscar.setPreferredSize(new Dimension(90, 38));
        btnBuscar.addActionListener(e -> buscarVehiculo());

        filaBuscar.add(txtPlaca,  BorderLayout.CENTER);
        filaBuscar.add(btnBuscar, BorderLayout.EAST);

        card.add(etiqueta("Placa del vehículo *"));
        card.add(Box.createVerticalStrut(4));
        card.add(filaBuscar);

        // Divisor
        card.add(Box.createVerticalStrut(20));
        card.add(divisor());
        card.add(Box.createVerticalStrut(16));

        // — Paso 2 —
        card.add(paso("2", "Datos del vehículo"));
        card.add(Box.createVerticalStrut(14));

        String[] tipos = {"AUTO", "MOTO", "CAMION"};
        cmbTipo = new JComboBox<>(tipos);
        cmbTipo.addActionListener(e -> cargarEspacios());
        estilizarCampo(cmbTipo);
        card.add(campoCon("Tipo de vehículo *", cmbTipo));
        card.add(Box.createVerticalStrut(10));

        txtMarca  = new JTextField(); estilizarCampo(txtMarca);
        txtModelo = new JTextField(); estilizarCampo(txtModelo);
        txtColor  = new JTextField(); estilizarCampo(txtColor);

        card.add(campoCon("Marca",  txtMarca));  card.add(Box.createVerticalStrut(10));
        card.add(campoCon("Modelo", txtModelo)); card.add(Box.createVerticalStrut(10));
        card.add(campoCon("Color",  txtColor));

        card.add(Box.createVerticalGlue());
        return card;
    }

    // ── Tarjeta derecha: asignación de espacio ──────────────────────────────

    private JPanel tarjetaEspacio() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 225), 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));

        card.add(paso("3", "Asignar espacio disponible"));
        card.add(Box.createVerticalStrut(14));

        cmbEspacio = new JComboBox<>();
        estilizarCampo(cmbEspacio);
        card.add(campoCon("Espacio *", cmbEspacio));
        card.add(Box.createVerticalStrut(10));

        // Contador de espacios disponibles
        lblEspaciosDisponibles = new JLabel(" ");
        lblEspaciosDisponibles.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblEspaciosDisponibles.setForeground(new Color(100, 100, 100));
        lblEspaciosDisponibles.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblEspaciosDisponibles);
        card.add(Box.createVerticalStrut(12));

        JButton btnRecargar = boton("↻  Recargar espacios", new Color(90, 100, 110));
        btnRecargar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRecargar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnRecargar.addActionListener(e -> cargarEspacios());
        card.add(btnRecargar);

        card.add(Box.createVerticalStrut(20));
        card.add(divisor());
        card.add(Box.createVerticalStrut(16));

        // Info informativa
        JPanel info = new JPanel(new BorderLayout(8, 0));
        info.setBackground(new Color(232, 240, 254));
        info.setBorder(new EmptyBorder(10, 12, 10, 12));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel icono = new JLabel("ℹ");
        icono.setFont(new Font("SansSerif", Font.BOLD, 16));
        icono.setForeground(MainFrame.COLOR_PRIMARIO);

        JLabel texto = new JLabel("<html><b>¿Cómo funciona?</b><br>" +
            "1. Ingresa la placa y haz clic en <b>Buscar</b>.<br>" +
            "2. Si el vehículo ya existe, sus datos se cargan automáticamente.<br>" +
            "3. Selecciona un espacio y haz clic en <b>Registrar Entrada</b>.</html>");
        texto.setFont(new Font("SansSerif", Font.PLAIN, 11));
        texto.setForeground(new Color(30, 60, 130));

        info.add(icono, BorderLayout.WEST);
        info.add(texto, BorderLayout.CENTER);
        card.add(info);

        card.add(Box.createVerticalGlue());

        cargarEspacios();
        return card;
    }

    // ── Footer con botón de acción ───────────────────────────────────────────

    private JPanel crearFooter() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 50));

        JButton btnRegistrar = boton("  ✔   Registrar Entrada", new Color(27, 94, 32));
        btnRegistrar.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnRegistrar.addActionListener(e -> registrarEntrada());
        panel.add(btnRegistrar, BorderLayout.CENTER);
        return panel;
    }

    // ── Helpers de UI ────────────────────────────────────────────────────────

    private JPanel paso(String num, String texto) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel badge = new JLabel(num);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(MainFrame.COLOR_PRIMARIO);
        badge.setPreferredSize(new Dimension(22, 22));
        badge.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(new Color(40, 40, 40));

        p.add(badge);
        p.add(lbl);
        return p;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(new Color(100, 100, 100));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel campoCon(String label, JComponent campo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        p.add(etiqueta(label));
        p.add(Box.createVerticalStrut(4));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(campo);
        return p;
    }

    private void estilizarCampo(JComponent c) {
        c.setPreferredSize(new Dimension(0, 36));
    }

    private JSeparator divisor() {
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(230, 230, 230));
        return sep;
    }

    private JButton boton(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void mostrarBanner(String texto, boolean error) {
        Color bg   = error ? new Color(255, 235, 238) : new Color(232, 245, 233);
        Color acc  = error ? new Color(229,  57,  53) : new Color( 76, 175,  80);
        Color fg   = error ? new Color(183,  28,  28) : new Color( 27,  94,  32);
        pnlBanner.setBackground(bg);
        pnlBanner.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, acc));
        lblBanner.setForeground(fg);
        lblBanner.setText(texto);
        pnlBanner.setVisible(true);
        revalidate();
    }

    // ── Lógica ───────────────────────────────────────────────────────────────

    private void buscarVehiculo() {
        String placa = txtPlaca.getText().trim().toUpperCase();
        if (placa.isEmpty()) return;
        Vehiculo v = vehiculoDAO.findByPlaca(placa);
        if (v != null) {
            txtPlaca.setText(v.getPlaca());
            cmbTipo.setSelectedItem(v.getTipo());
            txtMarca.setText(v.getMarca()  != null ? v.getMarca()  : "");
            txtModelo.setText(v.getModelo() != null ? v.getModelo() : "");
            txtColor.setText(v.getColor()  != null ? v.getColor()  : "");
            mostrarBanner("Vehículo encontrado — datos cargados automáticamente.", false);
        } else {
            mostrarBanner("Vehículo no registrado — completa los datos para darlo de alta.", true);
        }
        cargarEspacios();
    }

    private void cargarEspacios() {
        String tipo = (String) cmbTipo.getSelectedItem();
        List<Espacio> disponibles = espacioDAO.findDisponibles(tipo);
        cmbEspacio.removeAllItems();
        for (Espacio e : disponibles) cmbEspacio.addItem(e);
        int n = disponibles.size();
        lblEspaciosDisponibles.setText(n > 0
            ? n + " espacio(s) disponible(s) para " + tipo
            : "⚠  Sin espacios disponibles para " + tipo);
        lblEspaciosDisponibles.setForeground(n > 0 ? new Color(27, 94, 32) : new Color(183, 28, 28));
    }

    private void registrarEntrada() {
        String placa = txtPlaca.getText().trim().toUpperCase();
        String tipo  = (String) cmbTipo.getSelectedItem();

        if (placa.isEmpty()) {
            mostrarBanner("La placa es obligatoria.", true);
            txtPlaca.requestFocus();
            return;
        }
        if (cmbEspacio.getSelectedItem() == null) {
            mostrarBanner("No hay espacios disponibles para " + tipo + ". Selecciona otro tipo.", true);
            return;
        }

        Ticket existente = ticketDAO.findActivoPorPlaca(placa);
        if (existente != null) {
            mostrarBanner("El vehículo " + placa + " ya tiene el ticket activo: " + existente.getNumeroTicket(), true);
            return;
        }

        Espacio espacio = (Espacio) cmbEspacio.getSelectedItem();
        Vehiculo v = new Vehiculo(placa, tipo,
            txtMarca.getText().trim(), txtModelo.getText().trim(), txtColor.getText().trim());
        int vehiculoId = vehiculoDAO.guardar(v);
        if (vehiculoId < 0) { mostrarBanner("Error al guardar el vehículo.", true); return; }

        String numero = ticketDAO.generarNumeroTicket();
        Ticket ticket = new Ticket();
        ticket.setNumeroTicket(numero);
        ticket.setVehiculoId(vehiculoId);
        ticket.setEspacioId(espacio.getId());
        ticket.setUsuarioEntradaId(usuarioActual.getId());

        int ticketId = ticketDAO.guardar(ticket);
        if (ticketId < 0) { mostrarBanner("Error al generar el ticket.", true); return; }

        espacioDAO.setDisponible(espacio.getId(), false);

        mostrarBanner("✔  Entrada registrada — Ticket: " + numero + " | Espacio: " + espacio.getNumero(), false);

        JOptionPane.showMessageDialog(this,
            "ENTRADA REGISTRADA\n\n" +
            "Ticket :  " + numero + "\n" +
            "Placa  :  " + placa + "\n" +
            "Espacio:  " + espacio.getNumero() + " (Nivel " + espacio.getNivel() + ")\n" +
            "Tipo   :  " + tipo,
            "Entrada Exitosa", JOptionPane.INFORMATION_MESSAGE);

        limpiarFormulario();
        mainFrame.refrescarDashboard();
    }

    private void limpiarFormulario() {
        txtPlaca.setText(""); txtMarca.setText("");
        txtModelo.setText(""); txtColor.setText("");
        cmbTipo.setSelectedIndex(0);
        cargarEspacios();
        pnlBanner.setVisible(false);
        txtPlaca.requestFocus();
    }
}
