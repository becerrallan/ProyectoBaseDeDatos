package org.example.Controller;

import org.example.Model.DAO.ProveedorDAO;
import org.example.Model.Entity.Proveedor;

import java.util.List;

public class ProveedorController {
    private ProveedorDAO proveedorDao;

    public ProveedorController(ProveedorDAO proveedorDao) {
        this.proveedorDao = proveedorDao;
    }

    public List<Proveedor> listarProveedor(){
        return proveedorDao.listarProveedores();
    }

    public boolean insertarProveedor(Proveedor proveedor){
        return proveedorDao.insertarProveedor(proveedor);
    }

    public boolean actualizarProveedor(Proveedor proveedor){
        return proveedorDao.actualizarProveedor(proveedor);
    }

    public boolean eliminarProveedor(String nit){
        return proveedorDao.eliminarProveedor(nit);
    }

    public ProveedorDAO getProveedorDao() {
        return proveedorDao;
    }

    public void setProveedorDao(ProveedorDAO proveedorDao) {
        this.proveedorDao = proveedorDao;
    }
}
