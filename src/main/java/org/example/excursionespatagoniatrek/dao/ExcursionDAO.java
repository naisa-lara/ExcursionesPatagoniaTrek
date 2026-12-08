package org.example.excursionespatagoniatrek.dao;

import org.example.excursionespatagoniatrek.model.Excursion;

import java.util.List;

public interface ExcursionDAO {

    void insertar(Excursion excursion);

    void actualizar(Excursion excursion);

    void eliminar(String id);

    Excursion buscarPorId(String id);
    boolean existe(String id);
    List<Excursion> listar();
}
