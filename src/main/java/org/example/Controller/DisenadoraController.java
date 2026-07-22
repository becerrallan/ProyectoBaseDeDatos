package org.example.Controller;

import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.Entity.Disenadora;

import java.util.List;

public class DisenadoraController {
    private DisenadoraDAO disenadoraDao;

    public DisenadoraController(DisenadoraDAO disenadoraDao) {
        this.disenadoraDao = disenadoraDao;
    }

    public List<Disenadora> listarDisenadoras(){
        return disenadoraDao.listarDisenadoras();
    }

    public boolean insertarDisenadora(Disenadora disenadora){
        return disenadoraDao.insertarDisenadora(disenadora);
    }

    public boolean actualizarDisenadora(Disenadora disenadora){
        return disenadoraDao.actualizarDisenadora(disenadora);
    }

    public boolean eliminarDisenadora(String documento){
        return disenadoraDao.eliminarDisenadora(documento);
    }

    public DisenadoraDAO getDisenadoraDao() {
        return disenadoraDao;
    }

    public void setDisenadoraDao(DisenadoraDAO disenadoraDao) {
        this.disenadoraDao = disenadoraDao;
    }
}
