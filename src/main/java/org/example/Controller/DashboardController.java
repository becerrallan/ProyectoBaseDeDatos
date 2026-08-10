package org.example.Controller;

import org.example.Model.DAO.DashboardDAO;

import java.util.List;

public class DashboardController {
    private final DashboardDAO dashboardDAO;

    public DashboardController() {
        this.dashboardDAO = new DashboardDAO();
    }

    public int obtenerTotalClientes() {
        return dashboardDAO.contarClientes();
    }

    public int obtenerTotalPropiedades() {
        return dashboardDAO.contarPropiedades();
    }

    public int obtenerTotalProyectosEnProgreso() {
        return dashboardDAO.contarProyectosEnProgreso();
    }

    public List<DashboardDAO.DistribucionCliente> obtenerDistribucionClientes() {
        return dashboardDAO.obtenerDistribucionClientes();
    }

    public List<DashboardDAO.ActividadProyecto> obtenerActividadProyectos(String vista) {
        return dashboardDAO.obtenerActividadProyectos(vista);
    }
}
