package com.mycompany.estacionamiento.ui;

import com.mycompany.estacionamiento.dao.PagoDAO;
import com.mycompany.estacionamiento.models.Pago;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class ReportesPanel extends JPanel {

    private final PagoDAO pagoDAO = new PagoDAO();

    private JTextField txtFechaInicio, txtFechaFin;
    private JLabel lblTotalVehiculos, lblTotalIngresos, lblPromedioHoras;
    private DefaultTableModel modelResumen, modelDetalle;

    private static final NumberFormat FMT   = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ReportesPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(MainFrame.COLOR_BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel titulo = new JLabel("Reportes e Historial");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(MainFrame.COLOR_PRIMARIO);
        add(titulo, BorderLayout.NORTH);

        add(panelFiltros(), BorderLayout.WEST);
        add(panelTablas(),  BorderLayout.CENTER);
    }

    private JPanel panelFiltros() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(210, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,200,200), 1, true),
            new EmptyBorder(16, 12, 16, 12)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 4, 6, 4);
        c.gridx = 0; c.weightx = 1;

        JLabel sec = new JLabel("Filtro de Fechas");
        sec.setFont(new Font("SansSerif", Font.BOLD, 13));
        sec.setForeground(MainFrame.COLOR_PRIMARIO);
        c.gridy=0; panel.add(sec, c);

        c.gridy=1; panel.add(new JLabel("Fecha inicio (YYYY-MM-DD):"), c);
        txtFechaInicio = new JTextField(LocalDate.now().withDayOfMonth(1).format(FMT_FECHA));
        c.gridy=2; panel.add(txtFechaInicio, c);

        c.gridy=3; panel.add(new JLabel("Fecha fin (YYYY-MM-DD):"), c);
        txtFechaFin = new JTextField(LocalDate.now().format(FMT_FECHA));
        c.gridy=4; panel.add(txtFechaFin, c);

        JButton btnBuscar = new JButton("Generar Reporte");
        btnBuscar.setBackground(MainFrame.COLOR_PRIMARIO);
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFocusPainted(false);
        btnBuscar.addActionListener(e -> generarReporte());
        c.gridy=5; c.insets = new Insets(12, 4, 6, 4);
        panel.add(btnBuscar, c);

        c.insets = new Insets(6, 4, 6, 4);
        JSeparator sep = new JSeparator();
        c.gridy=6; panel.add(sep, c);

        JLabel secRes = new JLabel("Resumen");
        secRes.setFont(new Font("SansSerif", Font.BOLD, 13));
        secRes.setForeground(MainFrame.COLOR_PRIMARIO);
        c.gridy=7; panel.add(secRes, c);

        lblTotalVehiculos = stat(panel, c, 8, "Vehículos atendidos:");
        lblTotalIngresos  = stat(panel, c, 10, "Total ingresos:");
        lblPromedioHoras  = stat(panel, c, 12, "Prom. estadía (hrs):");

        c.gridy=14; c.weighty=1;
        panel.add(Box.createVerticalGlue(), c);

        return panel;
    }

    private JLabel stat(JPanel p, GridBagConstraints c, int row, String etiqueta) {
        c.gridy = row;
        p.add(new JLabel(etiqueta), c);
        JLabel val = new JLabel("-");
        val.setFont(new Font("SansSerif", Font.BOLD, 14));
        val.setForeground(MainFrame.COLOR_PRIMARIO);
        c.gridy = row + 1;
        p.add(val, c);
        return val;
    }

    private JPanel panelTablas() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 12));
        panel.setOpaque(false);

        // Tabla resumen por día
        String[] colsRes = {"Fecha", "Vehículos", "Ingresos", "Prom. Horas"};
        modelResumen = new DefaultTableModel(colsRes, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaRes = new JTable(modelResumen);
        estilizarTabla(tablaRes);
        JPanel pRes = new JPanel(new BorderLayout(0,4));
        pRes.setOpaque(false);
        JLabel lRes = new JLabel("Resumen Diario");
        lRes.setFont(new Font("SansSerif", Font.BOLD, 12));
        pRes.add(lRes, BorderLayout.NORTH);
        pRes.add(new JScrollPane(tablaRes), BorderLayout.CENTER);
        panel.add(pRes);

        // Tabla detalle
        String[] colsDet = {"Fecha/Hora", "Ticket", "Placa", "Tipo", "Tarifa", "Horas", "Monto", "Método"};
        modelDetalle = new DefaultTableModel(colsDet, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaDet = new JTable(modelDetalle);
        estilizarTabla(tablaDet);
        JPanel pDet = new JPanel(new BorderLayout(0,4));
        pDet.setOpaque(false);
        JLabel lDet = new JLabel("Detalle de Pagos");
        lDet.setFont(new Font("SansSerif", Font.BOLD, 12));
        pDet.add(lDet, BorderLayout.NORTH);
        pDet.add(new JScrollPane(tablaDet), BorderLayout.CENTER);
        panel.add(pDet);

        return panel;
    }

    private void estilizarTabla(JTable t) {
        t.setRowHeight(24);
        t.setFont(new Font("SansSerif", Font.PLAIN, 11));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        t.getTableHeader().setBackground(MainFrame.COLOR_PRIMARIO);
        t.getTableHeader().setForeground(Color.WHITE);
    }

    private void generarReporte() {
        String ini = txtFechaInicio.getText().trim();
        String fin = txtFechaFin.getText().trim();

        if (!ini.matches("\\d{4}-\\d{2}-\\d{2}") || !fin.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this,
                "Formato de fecha inválido. Usa YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<Pago> resumen;
            List<Object[]> detalle;

            @Override
            protected Void doInBackground() {
                resumen = pagoDAO.getResumenRango(ini, fin);
                detalle = pagoDAO.getDetalle(ini, fin);
                return null;
            }

            @Override
            protected void done() {
                // Actualizar resumen
                modelResumen.setRowCount(0);
                BigDecimal totalIng = BigDecimal.ZERO;
                int totalVeh = 0;
                BigDecimal sumHoras = BigDecimal.ZERO;

                for (Pago p : resumen) {
                    modelResumen.addRow(new Object[]{
                        p.getFecha(),
                        p.getTotalVehiculos(),
                        FMT.format(p.getTotalIngresos()),
                        p.getPromedioHoras()
                    });
                    totalIng = totalIng.add(p.getTotalIngresos());
                    totalVeh += p.getTotalVehiculos();
                    sumHoras = sumHoras.add(p.getPromedioHoras() != null ? p.getPromedioHoras() : BigDecimal.ZERO);
                }

                lblTotalVehiculos.setText(String.valueOf(totalVeh));
                lblTotalIngresos.setText(FMT.format(totalIng));
                lblPromedioHoras.setText(resumen.isEmpty() ? "-"
                    : sumHoras.divide(BigDecimal.valueOf(resumen.size()), 2, java.math.RoundingMode.HALF_UP).toPlainString());

                // Actualizar detalle
                modelDetalle.setRowCount(0);
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM HH:mm");
                for (Object[] row : detalle) {
                    modelDetalle.addRow(new Object[]{
                        sdf.format(row[0]),
                        row[1], row[2], row[3], row[4],
                        row[5], FMT.format(row[6]), row[7]
                    });
                }
            }
        };
        worker.execute();
    }
}
