package org.example.Controller;

import org.example.Model.DAO.ProyectoServicioDAO;
import org.example.Model.Entity.ProyectoServicio;

import java.util.List;

public class ProyectoServicioController {
    private ProyectoServicioDAO proyectoServiDao;

    public ProyectoServicioController(ProyectoServicioDAO proyectoServiDao) {
        this.proyectoServiDao = proyectoServiDao;
    }

    public List<ProyectoServicio> listarProyectoServicio(){
        return proyectoServiDao.listarProyectoServicios();
    }

    public boolean insertarProyectoServicio(ProyectoServicio proyectoServi){
        return proyectoServiDao.insertarProyectoServicio(proyectoServi);
    }

    public boolean actualizarProyectoServi(ProyectoServicio proyectoServi){
        return proyectoServiDao.actualizarProyectoServicio(proyectoServi);
    }

    public boolean eliminarProyectoServi(int idProyectoSer){
        return proyectoServiDao.eliminarProyectoServicio(idProyectoSer);
    }

    public ProyectoServicioDAO getProyectoServiDao() {
        return proyectoServiDao;
    }

    public void setProyectoServiDao(ProyectoServicioDAO proyectoServiDao) {
        this.proyectoServiDao = proyectoServiDao;
    }
}
