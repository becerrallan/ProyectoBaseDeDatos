package org.example.Controller;

import org.example.Model.DAO.FotografoDAO;
import org.example.Model.Entity.Fotografo;

import java.util.List;

public class FotografoController {
    private FotografoDAO fotografoDao;

    public FotografoController(FotografoDAO fotografoDao) {
        this.fotografoDao = fotografoDao;
    }

    public List<Fotografo> listarFotografos(){
        return fotografoDao.listarFotografos();
    }

    public boolean insertarFotografo(Fotografo fotografo){
        return fotografoDao.insertarFotografo(fotografo);
    }

    public boolean actualizarFotografo(Fotografo fotografo){
        return fotografoDao.actualizarFotografo(fotografo);
    }

    public boolean eliminarFotografo(String documento){
        return fotografoDao.eliminarFotografo(documento);
    }

    public FotografoDAO getFotografoDao() {
        return fotografoDao;
    }

    public void setFotografoDao(FotografoDAO fotografoDao) {
        this.fotografoDao = fotografoDao;
    }
}
