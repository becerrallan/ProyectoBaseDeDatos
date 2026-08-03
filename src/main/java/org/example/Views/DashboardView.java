package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import java.awt.*;

public class DashboardView extends JPanel {

    public DashboardView() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Encabezado
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        headerPanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel("📊 Panel de Control (Dashboard)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        
        JLabel lblSubtitle = new JLabel("Bienvenido al sistema de administración de base de datos.");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(150, 155, 165));

        headerPanel.add(lblTitle);
        headerPanel.add(lblSubtitle);
        add(headerPanel, BorderLayout.NORTH);

        // Contenido Principal (Tarjetas KPIs + Información)
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setOpaque(false);

        // Grid de Tarjetas de Resumen (KPI Cards)
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsPanel.setOpaque(false);

        cardsPanel.add(createKpiCard("Clientes", "Conectados a BD", "👥", new Color(52, 152, 219)));
        cardsPanel.add(createKpiCard("Proyectos", "En Ejecución", "📁", new Color(46, 204, 113)));
        cardsPanel.add(createKpiCard("Servicios", "Disponibles", "🛠️", new Color(155, 89, 182)));
        cardsPanel.add(createKpiCard("Pagos", "Registrados", "💳", new Color(241, 196, 15)));

        contentPanel.add(cardsPanel, BorderLayout.NORTH);

        // Panel Central con Información de bienvenida y arquitectura
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        infoPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: $Table.background");

        JLabel lblInfoTitle = new JLabel("🚀 Estado del Sistema");
        lblInfoTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        
        JTextArea txtDesc = new JTextArea(
                "• Arquitectura MVC activa (Model, View, Controller, DAO).\n" +
                "• Conexión a PostgreSQL mediante HikariCP Connection Pool.\n" +
                "• Interfaz estilizada con tema oscuro FlatDarkLaf.\n\n" +
                "Selecciona una opción del menú lateral para gestionar los registros del sistema."
        );
        txtDesc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtDesc.setEditable(false);
        txtDesc.setOpaque(false);
        txtDesc.setFocusable(false);

        infoPanel.add(lblInfoTitle);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(txtDesc);

        contentPanel.add(infoPanel, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, String subtitle, String icon, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: $Table.background");

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("SansSerif", Font.PLAIN, 32));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(accentColor);

        textPanel.add(lblTitle);
        textPanel.add(lblSub);

        card.add(lblIcon, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }
}
