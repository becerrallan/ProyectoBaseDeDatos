package org.example.Controller;

import org.example.Model.DAO.ArticuloDAO;
import org.example.Model.Entity.Articulo;

import java.util.List;

public class ArticuloController {
    private ArticuloDAO articuloDao;

    public ArticuloController(ArticuloDAO articuloDao) {
        this.articuloDao = articuloDao;
    }

    public List<Articulo> listarArticulos(){
        return articuloDao.listarArticulos();
    }

    public boolean insertarArticulo(Articulo articulo){
        return articuloDao.insertarArticulo(articulo);
    }

    public boolean actualizarArticulo( Articulo articulo){
        return articuloDao.actualizarArticulo(articulo);
    }

    public boolean eliminarArticulo(int idArticulo){
        return articuloDao.eliminarArticulo(idArticulo);
    }

    public ArticuloDAO getArticuloDao() {
        return articuloDao;
    }

    public void setArticuloDao(ArticuloDAO articuloDao) {
        this.articuloDao = articuloDao;
    }
}
