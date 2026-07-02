package com.mycompany.estacionamiento.ui;

import com.mycompany.estacionamiento.dao.EspacioDAO;
import com.mycompany.estacionamiento.dao.PagoDAO;
import com.mycompany.estacionamiento.dao.TarifaDAO;
import com.mycompany.estacionamiento.dao.TicketDAO;
import com.mycompany.estacionamiento.models.Pago;
import com.mycompany.estacionamiento.models.Tarifa;
import com.mycompany.estacionamiento.models.Ticket;
import com.mycompany.estacionamiento.models.Usuario;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;

public class SalidaVehiculoPanel extends JPanel {

    private final Usuario usuarioActual;
    private final MainFrame mainFrame;

    private final TicketDAO  ticketDAO  = new TicketDAO();
    private final TarifaDAO  tarifaDAO  = new TarifaDAO();
    private final PagoDAO    pagoDAO    = new PagoDAO();
    private final EspacioDAO espacioDAO = new EspacioDAO();

    // Búsqueda
    private JTextField txtBusqueda;

    // Detalles del ticket
    private JLabel lblNumTicket, lblPlaca, lblTipo, lblEspacio, lblEntrada, lblDuracion;
    private JLabel lblCostoGrande;

    // Pago
    private JToggleButton btnEfectivo, btnTarjeta;
    private JTextField txtPagoRecibido;
    private JLabel lblCambio, lblCambioValor;
    private JPanel pnlCambioRow;
    private JButton btnProcesar;

    // Banner
    private JPanel  pnlBanner;
    private JLabel  lblBanner;

    private Ticket     ticketActual;
    private Tarifa     tarifaActual;
    private BigDecimal costoCalculado = BigDecimal.ZERO;

    private static final NumberFormat   FMT = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy  HH:mm");

    public SalidaVehiculoPanel(Usuario usuario, MainFrame frame) {
        this.usuarioActual = usuario;
        this.mainFrame     = frame;
        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.COLOR_BG);
        buildUI();
    }

    // ── Construcción principal ──────────────────────────────────────────────

    private void buildUI() {
        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(),     BorderLayout.CENTER);
    }

    // ── Encabezado ──────────────────────────────────────────────────────────

    private JPanel crearEncabezado() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(28, 28, 0, 28));

        JLabel titulo = new JLabel("Salida y Cobro");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(MainFrame.COLOR_PRIMARIO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Busca el ticket por número (EST-...) o por placa del vehículo para procesar la salida.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(110, 110, 110));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Banner estado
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
        wrap.add(Box.createVerticalStrut(14));
        wrap.add(crearBarraBusqueda());
        wrap.add(Box.createVerticalStrut(10));
        wrap.add(pnlBanner);
        wrap.add(Box.createVerticalStrut(4));
        return wrap;
    }

    // ── Barra de búsqueda (ancho completo) ──────────────────────────────────

    private JPanel crearBarraBusqueda() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200), 1, true),
            new EmptyBorder(8, 12, 8, 8)
        ));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel icono = new JLabel("🔍  ");
        icono.setFont(new Font("SansSerif", Font.PLAIN, 16));

        txtBusqueda = new JTextField();
        txtBusqueda.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtBusqueda.setBorder(BorderFactory.createEmptyBorder());
        txtBusqueda.setToolTipText("Número de ticket (EST-YYYYMMDD-NNNNN) o placa del vehículo");
        txtBusqueda.addActionListener(e -> buscarTicket());

        JButton btnBuscar = new JButton("Buscar ticket");
        btnBuscar.setBackground(MainFrame.COLOR_PRIMARIO);
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnBuscar.setFocusPainted(false);
        btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBuscar.addActionListener(e -> buscarTicket());

        panel.add(icono,     BorderLayout.WEST);
        panel.add(txtBusqueda, BorderLayout.CENTER);
        panel.add(btnBuscar, BorderLayout.EAST);
        return panel;
    }

    // ── Cuerpo: tarjeta de detalles + tarjeta de pago ───────────────────────

    private JPanel crearCuerpo() {
        JPanel wrap = new JPanel(new GridLayout(1, 2, 20, 0));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(12, 28, 28, 28));
        wrap.add(tarjetaDetalles());
        wrap.add(tarjetaPago());
        return wrap;
    }

    // ── Tarjeta izquierda: detalles del ticket ───────────────────────────────

    private JPanel tarjetaDetalles() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 225), 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));

        // Encabezado de sección
        card.add(seccion("Detalles del Ticket"));
        card.add(Box.createVerticalStrut(16));

        // Filas de información
        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 12));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        lblNumTicket = new JLabel("-");
        lblPlaca     = new JLabel("-");
        lblTipo      = new JLabel("-");
        lblEspacio   = new JLabel("-");
        lblEntrada   = new JLabel("-");
        lblDuracion  = new JLabel("-");

        grid.add(filaInfo("Ticket:", lblNumTicket));
        grid.add(filaInfo("Placa:",  lblPlaca));
        grid.add(filaInfo("Tipo:",   lblTipo));
        grid.add(filaInfo("Espacio:",lblEspacio));
        grid.add(filaInfo("Entrada:", lblEntrada));
        grid.add(filaInfo("Tiempo:", lblDuracion));

        card.add(grid);
        card.add(Box.createVerticalStrut(20));
        card.add(divisor());
        card.add(Box.createVerticalStrut(18));

        // Total a cobrar — display grande
        JLabel lblTotalTit = new JLabel("TOTAL A COBRAR");
        lblTotalTit.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTotalTit.setForeground(new Color(120, 120, 120));
        lblTotalTit.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblCostoGrande = new JLabel("$0.00");
        lblCostoGrande.setFont(new Font("SansSerif", Font.BOLD, 36));
        lblCostoGrande.setForeground(MainFrame.COLOR_PRIMARIO);
        lblCostoGrande.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTotalTit);
        card.add(Box.createVerticalStrut(4));
        card.add(lblCostoGrande);

        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel filaInfo(String etiqueta, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);

        JLabel lEt = new JLabel(etiqueta);
        lEt.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lEt.setForeground(new Color(130, 130, 130));

        valor.setFont(new Font("SansSerif", Font.BOLD, 13));
        valor.setForeground(new Color(30, 30, 30));

        p.add(lEt,   BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    // ── Tarjeta derecha: forma de pago ───────────────────────────────────────

    private JPanel tarjetaPago() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 225), 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));

        card.add(seccion("Forma de Pago"));
        card.add(Box.createVerticalStrut(16));

        // Toggle EFECTIVO / TARJETA
        JPanel togglePanel = new JPanel(new GridLayout(1, 2, 0, 0));
        togglePanel.setOpaque(false);
        togglePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        togglePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        ButtonGroup bg = new ButtonGroup();
        btnEfectivo = toggleBtn("💵  Efectivo");
        btnTarjeta  = toggleBtn("💳  Tarjeta");
        bg.add(btnEfectivo);
        bg.add(btnTarjeta);
        btnEfectivo.setSelected(true);
        btnEfectivo.addActionListener(e -> actualizarCambio());
        btnTarjeta.addActionListener(e -> actualizarCambio());

        togglePanel.add(btnEfectivo);
        togglePanel.add(btnTarjeta);
        card.add(etiqueta("Método de pago *"));
        card.add(Box.createVerticalStrut(6));
        card.add(togglePanel);

        card.add(Box.createVerticalStrut(16));
        card.add(divisor());
        card.add(Box.createVerticalStrut(16));

        // Monto recibido
        txtPagoRecibido = new JTextField("0.00");
        txtPagoRecibido.setFont(new Font("SansSerif", Font.BOLD, 20));
        txtPagoRecibido.setHorizontalAlignment(SwingConstants.RIGHT);
        txtPagoRecibido.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        txtPagoRecibido.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPagoRecibido.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { actualizarCambio(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { actualizarCambio(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        card.add(etiqueta("Monto recibido ($)"));
        card.add(Box.createVerticalStrut(6));
        card.add(txtPagoRecibido);

        card.add(Box.createVerticalStrut(14));

        // Cambio
        pnlCambioRow = new JPanel(new BorderLayout(0, 2));
        pnlCambioRow.setOpaque(false);
        pnlCambioRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlCambioRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        lblCambio = new JLabel("Cambio a entregar");
        lblCambio.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblCambio.setForeground(new Color(120, 120, 120));

        lblCambioValor = new JLabel("$0.00");
        lblCambioValor.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblCambioValor.setForeground(new Color(27, 94, 32));

        pnlCambioRow.add(lblCambio,      BorderLayout.NORTH);
        pnlCambioRow.add(lblCambioValor, BorderLayout.CENTER);
        card.add(pnlCambioRow);

        card.add(Box.createVerticalStrut(20));
        card.add(divisor());
        card.add(Box.createVerticalStrut(16));

        // Botón procesar
        btnProcesar = new JButton("Procesar Pago y Salida  →");
        btnProcesar.setBackground(new Color(27, 94, 32));
        btnProcesar.setForeground(Color.WHITE);
        btnProcesar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnProcesar.setFocusPainted(false);
        btnProcesar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnProcesar.setEnabled(false);
        btnProcesar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnProcesar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnProcesar.addActionListener(e -> procesarPago());
        card.add(btnProcesar);

        card.add(Box.createVerticalGlue());
        return card;
    }

    // ── Helpers de UI ────────────────────────────────────────────────────────

    private JPanel seccion(String texto) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(new Color(40, 40, 40));

        JSeparator sep = new JSeparator();
        sep.setForeground(MainFrame.COLOR_PRIMARIO);

        p.add(lbl, BorderLayout.WEST);
        p.add(sep, BorderLayout.SOUTH);
        return p;
    }

    private JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(new Color(100, 100, 100));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JSeparator divisor() {
        JSeparator s = new JSeparator();
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setForeground(new Color(235, 235, 235));
        return s;
    }

    private JToggleButton toggleBtn(String texto) {
        JToggleButton btn = new JToggleButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                if (isSelected()) {
                    g.setColor(MainFrame.COLOR_PRIMARIO);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    setForeground(Color.WHITE);
                } else {
                    g.setColor(new Color(245, 245, 248));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    setForeground(new Color(60, 60, 60));
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void mostrarBanner(String texto, boolean error) {
        Color bg  = error ? new Color(255, 235, 238) : new Color(232, 245, 233);
        Color acc = error ? new Color(229,  57,  53) : new Color( 76, 175,  80);
        Color fg  = error ? new Color(183,  28,  28) : new Color( 27,  94,  32);
        pnlBanner.setBackground(bg);
        pnlBanner.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, acc));
        lblBanner.setForeground(fg);
        lblBanner.setText(texto);
        pnlBanner.setVisible(true);
        revalidate();
    }

    // ── Lógica ───────────────────────────────────────────────────────────────

    private void buscarTicket() {
        String busq = txtBusqueda.getText().trim();
        if (busq.isEmpty()) return;

        Ticket t = busq.toUpperCase().startsWith("EST-")
            ? ticketDAO.findActivoPorNumero(busq.toUpperCase())
            : ticketDAO.findActivoPorPlaca(busq.toUpperCase());

        if (t == null) {
            mostrarBanner("No se encontró un ticket activo para: " + busq, true);
            limpiar();
            return;
        }

        ticketActual = t;
        tarifaActual = tarifaDAO.findByTipo(t.getTipoVehiculo());

        // Calcular costo
        long minutos = Math.max(1, t.getMinutosTranscurridos());
        costoCalculado = tarifaActual.getPrecioHora()
            .multiply(BigDecimal.valueOf(Math.ceil(minutos / 15.0) * 0.25))
            .setScale(2, RoundingMode.HALF_UP);
        if (costoCalculado.compareTo(tarifaActual.getPrecioFraccion()) < 0)
            costoCalculado = tarifaActual.getPrecioFraccion();

        // Mostrar detalles
        lblNumTicket.setText(t.getNumeroTicket());
        lblPlaca.setText(t.getPlaca());
        lblTipo.setText(t.getTipoVehiculo());
        lblEspacio.setText(t.getEspacio() + "  (Nivel " + t.getNivel() + ")");
        lblEntrada.setText(SDF.format(t.getHoraEntrada()));
        lblDuracion.setText(t.getDuracionFormateada());
        lblCostoGrande.setText(FMT.format(costoCalculado));

        txtPagoRecibido.setText(costoCalculado.toPlainString());
        btnProcesar.setEnabled(true);
        mostrarBanner("Ticket encontrado — revisa los detalles y procesa el pago.", false);
        actualizarCambio();
    }

    private void actualizarCambio() {
        if (ticketActual == null) return;
        boolean esTarjeta = btnTarjeta.isSelected();
        pnlCambioRow.setVisible(!esTarjeta);

        if (!esTarjeta) {
            try {
                BigDecimal recibido = new BigDecimal(txtPagoRecibido.getText().replace(",", "").trim());
                BigDecimal cambio   = recibido.subtract(costoCalculado);
                lblCambioValor.setText(FMT.format(cambio.max(BigDecimal.ZERO)));
                lblCambioValor.setForeground(cambio.compareTo(BigDecimal.ZERO) >= 0
                    ? new Color(27, 94, 32) : Color.RED);
                btnProcesar.setEnabled(cambio.compareTo(BigDecimal.ZERO) >= 0);
            } catch (NumberFormatException ignore) {}
        } else {
            btnProcesar.setEnabled(true);
        }
    }

    private void procesarPago() {
        if (ticketActual == null) return;

        String metodo   = btnTarjeta.isSelected() ? "TARJETA" : "EFECTIVO";
        BigDecimal recibido;
        try {
            recibido = new BigDecimal(txtPagoRecibido.getText().replace(",", "").trim());
        } catch (NumberFormatException e) {
            mostrarBanner("Monto inválido. Ingresa un número.", true);
            return;
        }

        if ("EFECTIVO".equals(metodo) && recibido.compareTo(costoCalculado) < 0) {
            mostrarBanner("El monto recibido es insuficiente.", true);
            return;
        }

        long minutos = Math.max(1, ticketActual.getMinutosTranscurridos());
        BigDecimal horas = BigDecimal.valueOf(Math.ceil(minutos / 15.0) * 0.25)
            .setScale(2, RoundingMode.HALF_UP);

        Pago pago = new Pago();
        pago.setTicketId(ticketActual.getId());
        pago.setTarifaId(tarifaActual.getId());
        pago.setHoras(horas);
        pago.setMonto(costoCalculado);
        pago.setMetodoPago(metodo);

        if (!pagoDAO.guardar(pago)) {
            mostrarBanner("Error al registrar el pago en la base de datos.", true);
            return;
        }

        ticketDAO.cerrar(ticketActual.getId(), usuarioActual.getId());
        espacioDAO.setDisponible(ticketActual.getEspacioId(), true);

        BigDecimal cambio = "EFECTIVO".equals(metodo) ? recibido.subtract(costoCalculado) : BigDecimal.ZERO;

        JOptionPane.showMessageDialog(this,
            "PAGO PROCESADO EXITOSAMENTE\n\n" +
            "Ticket  :  " + ticketActual.getNumeroTicket() + "\n" +
            "Placa   :  " + ticketActual.getPlaca() + "\n" +
            "Duración:  " + ticketActual.getDuracionFormateada() + "\n" +
            "Tarifa  :  " + FMT.format(tarifaActual.getPrecioHora()) + " / hora\n" +
            "Total   :  " + FMT.format(costoCalculado) + "\n" +
            "Método  :  " + metodo +
            ("EFECTIVO".equals(metodo) ? "\nCambio  :  " + FMT.format(cambio) : ""),
            "Pago Exitoso", JOptionPane.INFORMATION_MESSAGE);

        limpiar();
        mainFrame.refrescarDashboard();
    }

    private void limpiar() {
        ticketActual   = null;
        tarifaActual   = null;
        costoCalculado = BigDecimal.ZERO;

        txtBusqueda.setText("");
        lblNumTicket.setText("-"); lblPlaca.setText("-");
        lblTipo.setText("-"); lblEspacio.setText("-");
        lblEntrada.setText("-"); lblDuracion.setText("-");
        lblCostoGrande.setText("$0.00");
        txtPagoRecibido.setText("0.00");
        lblCambioValor.setText("$0.00");
        btnEfectivo.setSelected(true);
        btnProcesar.setEnabled(false);
        pnlBanner.setVisible(false);
    }
}
