package org.example.Controller;

import org.example.Model.DAO.ClienteDAO;
import org.example.Model.Entity.Cliente;

import java.util.List;

public class ClienteController {
    private ClienteDAO clienteDao;

    public ClienteController(ClienteDAO clienteDao) {
        this.clienteDao = clienteDao;
    }

    public List<Cliente> obtenerClientes() {
        return clienteDao.listarClientes();
    }
    public boolean crearCliente(Cliente cliente) {
        return clienteDao.insertarCliente(cliente);
    }
    public boolean modificarCliente(Cliente cliente) {
        return clienteDao.actualizarCliente(cliente);
    }

    public boolean eliminarCliente(String documento) {
        return clienteDao.deleteCliente(documento);
    }

    public ClienteDAO getClienteDao() {
        return clienteDao;
    }

    public void setClienteDao(ClienteDAO clienteDao) {
        this.clienteDao = clienteDao;
    }
}
