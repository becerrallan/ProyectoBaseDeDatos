package org.example.Controller;

import org.example.Model.DAO.ControlCambioDAO;
import org.example.Model.Entity.ControlCambio;

import java.util.List;

public class ControlCambioController {
    private ControlCambioDAO controlDao;

    public ControlCambioController(ControlCambioDAO controlDao) {
        this.controlDao = controlDao;
    }

    public List<ControlCambio> listarCambios(){
        return controlDao.listarCambios();
    }

    public ControlCambioDAO getControlDao() {
        return controlDao;
    }

    public void setControlDao(ControlCambioDAO controlDao) {
        this.controlDao = controlDao;
    }
}
