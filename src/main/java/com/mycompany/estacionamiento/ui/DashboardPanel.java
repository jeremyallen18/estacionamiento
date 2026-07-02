package com.mycompany.estacionamiento.ui;

import com.mycompany.estacionamiento.dao.EspacioDAO;
import com.mycompany.estacionamiento.dao.PagoDAO;
import com.mycompany.estacionamiento.dao.TicketDAO;
import com.mycompany.estacionamiento.models.Espacio;
import com.mycompany.estacionamiento.models.Ticket;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {

    private final EspacioDAO espacioDAO = new EspacioDAO();
    private final TicketDAO  ticketDAO  = new TicketDAO();
    private final PagoDAO    pagoDAO    = new PagoDAO();

    private JLabel lblTotal, lblDisponibles, lblOcupados, lblIngresos;
    private JPanel gridEspacios;
    private DefaultTableModel tablaModel;
    private final javax.swing.Timer timer;

    private static final NumberFormat FMT_MONEDA =
        NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(MainFrame.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(crearTarjetas(), BorderLayout.NORTH);
        add(crearCentro(),   BorderLayout.CENTER);

        // Auto-refresh cada 30 segundos
        timer = new javax.swing.Timer(30_000, e -> actualizar());
        timer.start();

        actualizar();
    }

    // — Tarjetas de estadísticas —
    private JPanel crearTarjetas() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setOpaque(false);

        lblTotal       = new JLabel("0", SwingConstants.CENTER);
        lblDisponibles = new JLabel("0", SwingConstants.CENTER);
        lblOcupados    = new JLabel("0", SwingConstants.CENTER);
        lblIngresos    = new JLabel("$0.00", SwingConstants.CENTER);

        panel.add(tarjeta("Total Espacios", lblTotal,       new Color(63, 81, 181)));
        panel.add(tarjeta("Disponibles",    lblDisponibles, new Color(56, 142, 60)));
        panel.add(tarjeta("Ocupados",       lblOcupados,    new Color(211, 47, 47)));
        panel.add(tarjeta("Ingresos Hoy",   lblIngresos,    new Color(245, 124, 0)));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(0, 100));
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel tarjeta(String titulo, JLabel valorLbl, Color color) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(color);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTit = new JLabel(titulo, SwingConstants.CENTER);
        lblTit.setForeground(new Color(220, 230, 255));
        lblTit.setFont(new Font("SansSerif", Font.PLAIN, 11));

        valorLbl.setForeground(Color.WHITE);
        valorLbl.setFont(new Font("SansSerif", Font.BOLD, 28));

        card.add(lblTit,  BorderLayout.NORTH);
        card.add(valorLbl, BorderLayout.CENTER);
        card.setOpaque(true);
        return card;
    }

    // — Panel central: mapa de espacios + tabla —
    private JPanel crearCentro() {
        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setOpaque(false);

        // Mapa de espacios
        JPanel mapaWrapper = new JPanel(new BorderLayout(0, 6));
        mapaWrapper.setOpaque(false);
        JLabel lblMapa = new JLabel("Mapa de Espacios", SwingConstants.CENTER);
        lblMapa.setFont(new Font("SansSerif", Font.BOLD, 13));
        mapaWrapper.add(lblMapa, BorderLayout.NORTH);

        gridEspacios = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 6));
        gridEspacios.setBackground(Color.WHITE);
        JScrollPane scrollMapa = new JScrollPane(gridEspacios);
        scrollMapa.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mapaWrapper.add(scrollMapa, BorderLayout.CENTER);

        // Leyenda
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        leyenda.setOpaque(false);
        leyenda.add(chip("Disponible", MainFrame.COLOR_DISPONIBLE));
        leyenda.add(chip("Ocupado",    MainFrame.COLOR_OCUPADO));
        mapaWrapper.add(leyenda, BorderLayout.SOUTH);

        // Tabla de tickets activos
        JPanel tablaWrapper = new JPanel(new BorderLayout(0, 6));
        tablaWrapper.setOpaque(false);
        JLabel lblTabla = new JLabel("Vehículos en el Estacionamiento", SwingConstants.CENTER);
        lblTabla.setFont(new Font("SansSerif", Font.BOLD, 13));
        tablaWrapper.add(lblTabla, BorderLayout.NORTH);

        String[] cols = {"Ticket", "Placa", "Tipo", "Espacio", "Entrada", "Tiempo"};
        tablaModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(tablaModel);
        tabla.setRowHeight(26);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        tablaWrapper.add(scrollTabla, BorderLayout.CENTER);

        centro.add(mapaWrapper);
        centro.add(tablaWrapper);
        return centro;
    }

    private JLabel chip(String texto, Color color) {
        JLabel l = new JLabel("  " + texto + "  ");
        l.setOpaque(true);
        l.setBackground(color);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.PLAIN, 10));
        return l;
    }

    // — Actualización de datos —
    public void actualizar() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Map<String, Integer> conteos;
            BigDecimal ingresos;
            List<Espacio> espacios;
            List<Ticket> tickets;

            @Override
            protected Void doInBackground() {
                conteos   = espacioDAO.getConteos();
                ingresos  = pagoDAO.getIngresosHoy();
                espacios  = espacioDAO.findAll();
                tickets   = ticketDAO.findActivos();
                return null;
            }

            @Override
            protected void done() {
                lblTotal.setText(String.valueOf(conteos.getOrDefault("total", 0)));
                lblDisponibles.setText(String.valueOf(conteos.getOrDefault("disponibles", 0)));
                lblOcupados.setText(String.valueOf(conteos.getOrDefault("ocupados", 0)));
                lblIngresos.setText(FMT_MONEDA.format(ingresos));

                actualizarGrid(espacios);
                actualizarTabla(tickets);
            }
        };
        worker.execute();
    }

    private void actualizarGrid(List<Espacio> espacios) {
        gridEspacios.removeAll();
        for (Espacio e : espacios) {
            JLabel lbl = new JLabel(e.getNumero(), SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setBackground(e.isDisponible() ? MainFrame.COLOR_DISPONIBLE : MainFrame.COLOR_OCUPADO);
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
            lbl.setPreferredSize(new Dimension(54, 36));
            lbl.setToolTipText(e.getNumero() + " – " + e.getTipo() + " – Nivel " + e.getNivel()
                + " – " + (e.isDisponible() ? "DISPONIBLE" : "OCUPADO"));
            gridEspacios.add(lbl);
        }
        gridEspacios.revalidate();
        gridEspacios.repaint();
    }

    private void actualizarTabla(List<Ticket> tickets) {
        tablaModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM");
        for (Ticket t : tickets) {
            tablaModel.addRow(new Object[]{
                t.getNumeroTicket(),
                t.getPlaca(),
                t.getTipoVehiculo(),
                t.getEspacio() + " (Niv." + t.getNivel() + ")",
                sdf.format(t.getHoraEntrada()),
                t.getDuracionFormateada()
            });
        }
    }

    // FlowLayout que hace wrap automático
    private static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            return layoutSize(target, false);
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0) targetWidth = Integer.MAX_VALUE;
                int hgap = getHgap(), vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);
                int width = 0, height = 0, rowHeight = 0, rowWidth = 0;
                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component c = target.getComponent(i);
                    if (!c.isVisible()) continue;
                    Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                    if (rowWidth + d.width > maxWidth) {
                        width = Math.max(width, rowWidth);
                        height += rowHeight + vgap;
                        rowWidth = d.width + hgap;
                        rowHeight = d.height;
                    } else {
                        rowWidth += d.width + hgap;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                width = Math.max(width, rowWidth);
                height += rowHeight + insets.top + insets.bottom + vgap * 2;
                return new Dimension(width, height);
            }
        }
    }
}
