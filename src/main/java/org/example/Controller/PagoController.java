package org.example.Controller;

import org.example.Model.DAO.PagoDAO;
import org.example.Model.Entity.Pago;

import java.util.List;

public class PagoController {
    private PagoDAO pagoDao;

    public PagoController(PagoDAO pagoDao) {
        this.pagoDao = pagoDao;
    }

    public List<Pago> listarPagos(){
        return pagoDao.listarPagos();
    }

    public boolean insertarPago(Pago pago){
        return pagoDao.insertarPago(pago);
    }

    public boolean actualizarPago(Pago pago){
        return pagoDao.actualizarPago(pago);
    }

    public boolean eliminarPago(String numero){
        return pagoDao.eliminarPago(numero);
    }

    public PagoDAO getPagoDao() {
        return pagoDao;
    }

    public void setPagoDao(PagoDAO pagoDao) {
        this.pagoDao = pagoDao;
    }
}
