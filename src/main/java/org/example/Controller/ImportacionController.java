package org.example.Controller;

import org.example.Model.DAO.ImportacionDAO;

import java.io.File;
import java.util.function.Consumer;

public class ImportacionController {
    private ImportacionDAO importacionDao;

    public ImportacionController(ImportacionDAO importacionDao) {
        this.importacionDao = importacionDao;
    }

    public ImportacionDAO.Resultado importarArchivos(File carpeta, boolean limpiarAntes, Consumer<String> log) {
        return importacionDao.importar(carpeta, limpiarAntes, log);
    }

    public ImportacionDAO getImportacionDao() {
        return importacionDao;
    }

    public void setImportacionDao(ImportacionDAO importacionDao) {
        this.importacionDao = importacionDao;
    }
}
