package org.example.Controller;

import org.example.Model.DAO.TransaccionDAO;
import org.example.Model.Entity.Pago;
import org.example.Model.Entity.Proyecto;
import org.example.Model.Entity.ProyectoServicio;

import java.util.List;

public class TransaccionController {

    private TransaccionDAO transaccionDAO;

    public TransaccionController() {
        this.transaccionDAO = new TransaccionDAO();
    }

    /**
     * Valida los datos y delega la ejecución de la transacción al DAO.
     */
    public boolean registrarProyectoCompleto(Proyecto proyecto, List<ProyectoServicio> servicios, Pago pagoInicial) {
        // Validaciones básicas de integridad
        if (proyecto == null || proyecto.getCodigo() == null || proyecto.getCodigo().trim().isEmpty()) {
            System.err.println("Error: El proyecto debe tener un código válido.");
            return false;
        }

        if (servicios == null || servicios.isEmpty()) {
            System.err.println("Error: El proyecto debe tener al menos un servicio asignado.");
            return false;
        }

        if (pagoInicial == null || pagoInicial.getMonto() == null) {
            System.err.println("Error: El proyecto debe tener un pago inicial (anticipo).");
            return false;
        }

        // Delegar al DAO para que ejecute la transacción
        return transaccionDAO.registrarProyectoCompleto(proyecto, servicios, pagoInicial);
    }
}
