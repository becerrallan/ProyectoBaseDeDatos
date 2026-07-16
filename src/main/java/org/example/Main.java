package org.example;

import org.example.Model.DAO.ClienteDAO;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.TipoCliente;

import java.time.LocalDate;
import java.util.List;


public class Main {
    public static void main(String[] args)  {


        Cliente nuevoCliente = new Cliente(
                "099674232",
                "CÉDULA",
                "Martin",
                "Lema",
                TipoCliente.Inmobiliaria,
                "+5939855434432",
                "martin.lema@email.com",
                "Manta",
                "Av. Malecón #4-12",
                LocalDate.now()
        );

        ClienteDAO clienteDao = new ClienteDAO();
        //clienteDao.insertarCliente(nuevoCliente);
        //clienteDao.deleteCliente(1);
        List<Cliente> clientes = clienteDao.listarClientes();
        for ( Cliente cliente : clientes){
            System.out.println(cliente);
        }

    }
}