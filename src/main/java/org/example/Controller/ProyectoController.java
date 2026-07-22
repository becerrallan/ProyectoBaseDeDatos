package org.example.Controller;

import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.Entity.Proyecto;

import java.util.List;

public class ProyectoController {
    private ProyectoDAO proyectoDao;

    public ProyectoController(ProyectoDAO proyectoDao) {
        this.proyectoDao = proyectoDao;
    }

    public List<Proyecto> listarProyectos(){
        return proyectoDao.listarProyectos();
    }

    public boolean insertarProyecto(Proyecto proyecto){
        return proyectoDao.insertarProyecto(proyecto);
    }

    public boolean eliminarProyecto( String codigo){
        return proyectoDao.eliminarProyecto(codigo);
    }

    public boolean actualizarProyecto(Proyecto proyecto){
        return proyectoDao.actualizarProyecto(proyecto);
    }

    public ProyectoDAO getProyectoDao() {
        return proyectoDao;
    }

    public void setProyectoDao(ProyectoDAO proyectoDao) {
        this.proyectoDao = proyectoDao;
    }
}
