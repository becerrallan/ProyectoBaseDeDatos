package org.example;

import com.formdev.flatlaf.FlatDarkLaf;
import org.example.Views.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 1. Configurar el tema oscuro moderno FlatLaf
        FlatDarkLaf.setup();

        // 2. Inicializar la interfaz gráfica en el Event Dispatch Thread (EDT) de Swing
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}