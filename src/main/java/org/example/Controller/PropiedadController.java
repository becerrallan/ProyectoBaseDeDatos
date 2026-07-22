package org.example.Controller;

import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.Entity.Propiedad;

import java.util.List;

public class PropiedadController {
    private PropiedadDAO propiedadDao;

    public PropiedadController(PropiedadDAO propiedadDao) {
        this.propiedadDao = propiedadDao;
    }

    public List<Propiedad> listarPropiedad(){
        return propiedadDao.listarPropiedades();
    }

    public boolean insertarPropiedad(Propiedad propiedad){
        return propiedadDao.insertarPropiedad(propiedad);
    }

    public boolean actualizarPropiedad(Propiedad propiedad){
        return propiedadDao.actualizarPropiedad(propiedad);
    }

    public boolean eliminarPropiedad(int idPropiedad){
        return propiedadDao.eliminarPropiedad(idPropiedad);
    }

    public PropiedadDAO getPropiedadDao() {
        return propiedadDao;
    }

    public void setPropiedadDao(PropiedadDAO propiedadDao) {
        this.propiedadDao = propiedadDao;
    }
}
