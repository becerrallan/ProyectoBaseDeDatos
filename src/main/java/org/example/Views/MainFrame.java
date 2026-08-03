package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    public MainFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("Sistema de Gestión de Base de Datos - Enterprise ERP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 768);
        setLocationRelativeTo(null); // Centrar en pantalla
        setLayout(new BorderLayout());

        // 1. Crear el Sidebar Lateral (Izquierda)
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // 2. Crear el Contenedor Central con CardLayout
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        // Añadir vistas iniciales al CardLayout
        mainContentPanel.add(new DashboardView(), "DASHBOARD");
        mainContentPanel.add(new ReportesView(), "REPORTES");
        mainContentPanel.add(new ClienteView(), "CLIENTES");
        mainContentPanel.add(new PropiedadView(), "PROPIEDADES");
        mainContentPanel.add(new ProyectoView(), "PROYECTOS");
        mainContentPanel.add(new RegistroProyectoView(), "REGISTRO_PROYECTO");
        mainContentPanel.add(new ServicioView(), "SERVICIOS");
        mainContentPanel.add(new ProveedorView(), "PROVEEDORES");
        mainContentPanel.add(new PagoView(), "PAGOS");
        mainContentPanel.add(new ArticuloView(), "ARTICULOS");
        mainContentPanel.add(new DisenadoraView(), "DISENADORAS");
        mainContentPanel.add(new FotografoView(), "FOTOGRAFOS");
        mainContentPanel.add(new ProyectoServicioView(), "PROYECTO_SERVICIO");

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(240, getHeight()));
        sidebar.setBackground(new Color(25, 27, 33)); // Tono oscuro estilizado para la barra lateral
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        // Título / Logo del Sistema
        JLabel lblTitle = new JLabel("⚡ ERP Database");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Gestión Administrativa");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(140, 145, 155));
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblTitle);
        sidebar.add(lblSubtitle);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        // Botones de Navegación
        sidebar.add(createNavButton("📊 Dashboard", "DASHBOARD"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("📈 Reportes", "REPORTES"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("👥 Clientes", "CLIENTES"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("🏠 Propiedades", "PROPIEDADES"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("📁 Proyectos", "PROYECTOS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("🌟 Nuevo Proyecto", "REGISTRO_PROYECTO"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("🛠️ Servicios", "SERVICIOS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("🚚 Proveedores", "PROVEEDORES"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("💳 Pagos", "PAGOS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("🛋️ Artículos", "ARTICULOS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("👩‍🎨 Diseñadoras", "DISENADORAS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("📷 Fotógrafos", "FOTOGRAFOS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("🔗 Proy-Servicio", "PROYECTO_SERVICIO"));

        // Espaciador flexible al final
        sidebar.add(Box.createVerticalGlue());

        // Footer del Sidebar
        JLabel lblVersion = new JLabel("v2.0.0 - PostgreSQL");
        lblVersion.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblVersion.setForeground(new Color(100, 105, 115));
        lblVersion.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblVersion);

        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        
        // Estilo FlatLaf para botones planos
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        
        btn.addActionListener(e -> cardLayout.show(mainContentPanel, cardName));
        return btn;
    }

    private JPanel createPlaceholderPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        label.setForeground(new Color(150, 150, 160));
        panel.add(label);
        return panel;
    }
}
