package com.mycompany.estacionamiento.ui;

import com.mycompany.estacionamiento.dao.UsuarioDAO;
import com.mycompany.estacionamiento.models.Usuario;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JLabel lblError = new JLabel(" ");
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginFrame() {
        setTitle("Acceso al Sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(420, 320);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // — Encabezado —
        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        header.setBackground(new Color(26, 35, 126));
        header.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblTitle = new JLabel("CONTROL DE ESTACIONAMIENTO", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("TEST Tianguistenco – ISC", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(200, 210, 255));

        header.add(lblTitle);
        header.add(lblSub);

        // — Formulario —
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(24, 36, 16, 36));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 4, 5, 4);

        addRow(form, c, 0, "Usuario:", txtUsuario);
        addRow(form, c, 1, "Contraseña:", txtPassword);

        // Botón
        JButton btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setBackground(new Color(26, 35, 126));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> intentarLogin());

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        c.insets = new Insets(14, 4, 4, 4);
        form.add(btnLogin, c);

        // Mensaje de error
        lblError.setForeground(Color.RED);
        lblError.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblError.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridy = 3;
        form.add(lblError, c);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);

        setContentPane(root);

        // Enter en password dispara login
        txtPassword.addActionListener(e -> intentarLogin());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = row; c.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(lbl, c);

        c.gridx = 1; c.weightx = 1;
        panel.add(field, c);
    }

    private void intentarLogin() {
        String usuario = txtUsuario.getText().trim();
        String pass    = new String(txtPassword.getPassword());

        if (usuario.isEmpty() || pass.isEmpty()) {
            lblError.setText("Ingresa usuario y contraseña.");
            return;
        }

        Usuario u = usuarioDAO.autenticar(usuario, pass);
        if (u != null) {
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame(u).setVisible(true));
        } else {
            lblError.setText("Usuario o contraseña incorrectos.");
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
}
