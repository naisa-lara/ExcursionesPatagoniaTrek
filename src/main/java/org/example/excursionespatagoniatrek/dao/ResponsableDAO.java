package org.example.excursionespatagoniatrek.dao;

import org.example.excursionespatagoniatrek.model.Responsable;

import java.util.List;

public interface ResponsableDAO {

    void insertar(Responsable responsable);
    boolean existe(String documento);
    List<Responsable>listar();
}
