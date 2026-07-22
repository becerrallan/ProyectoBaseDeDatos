package org.example.Controller;

import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.Servicio;

import java.util.List;

public class ServicioController {
    private ServicioDAO servicioDao;

    public ServicioController(ServicioDAO servicioDao) {
        this.servicioDao = servicioDao;
    }

    public List<Servicio> listarServicio(){
        return servicioDao.listarServicios();
    }

    public boolean insertarServicio(Servicio servicio){
        return servicioDao.insertarServicio(servicio);
    }

    public boolean actualizarServicio(Servicio servicio){
        return servicioDao.actualizarServicio(servicio);
    }

    public boolean eliminarServicio(int idServicio){
        return servicioDao.eliminarServicio(idServicio);
    }

    public ServicioDAO getServicioDao() {
        return servicioDao;
    }

    public void setServicioDao(ServicioDAO servicioDao) {
        this.servicioDao = servicioDao;
    }
}
