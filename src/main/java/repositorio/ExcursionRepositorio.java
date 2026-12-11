package repositorio;

import org.example.excursionespatagoniatrek.dao.ExcursionDAO;
import org.example.excursionespatagoniatrek.dao.ResponsableDAO;
import org.example.excursionespatagoniatrek.exception.ReglaNegocioException;
import org.example.excursionespatagoniatrek.model.Estado;
import org.example.excursionespatagoniatrek.model.Excursion;
import org.example.excursionespatagoniatrek.model.Responsable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcursionRepositorio {

    private final ExcursionDAO excursionDAO;
    private final ResponsableDAO responsableDAO;

    private final List<Excursion> excursiones = new ArrayList<>();
    public ExcursionRepositorio(ExcursionDAO excursionDAO, ResponsableDAO responsableDAO) {
        this.excursionDAO = excursionDAO;
        this.responsableDAO = responsableDAO;
    }
    public List<Excursion> listar() {
        return new ArrayList<>(excursiones);
    }
    public List<Excursion> buscar(String texto) {
        List<Excursion> resultado = new ArrayList<>(excursiones);
        if (texto == null ||texto.trim().isEmpty()) {
            return resultado;
        }
    String buscado = texto.trim().toLowerCase();
        Iterator<Excursion> iterator = resultado.iterator();
        while (iterator.hasNext()) {
        Excursion e = iterator.next();
        if(!coincide(e, buscado)) {
            iterator.remove();
        }
    }
        return resultado;
}
    public List<Responsable> listarResponsable() {
        return responsableDAO.listar();
    }
    public String sugerirId(String codigoTipo) {
        String prefijo = "PT-" + codigoTipo;
        int mayor = 0;
        for (Excursion e : excursiones) {
            if (e.getId().startsWith(prefijo)) {
                int numero = Integer.parseInt(e.getId().substring(6));
                if (numero > mayor) {
                    mayor = numero;
                }
            }
        }
        return String.format("%s%03d", prefijo, mayor + 1);
    }
    public  void Registrar(Excursion nueva, boolean responsableEsNuevo) throws ReglaNegocioException {
        if(nueva.getEstado()!= Estado.RESERVADA) {
            throw new ReglaNegocioException("Una excursion nueva siempre se registrado en Estado Reservado");
        }
        if(nueva.getFechaSalida().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de salida no puede ser anterior a la de hoy,");
        }
        if(excursionDAO.existe(nueva.getId())) {
            throw new ReglaNegocioException("La excursion ya existe" + nueva.getId() + ".");
        }
        asegurarResponsable(nueva.getResponsable(),responsableEsNuevo);
            excursionDAO.insertar(nueva);
            recargar();
    }
}

