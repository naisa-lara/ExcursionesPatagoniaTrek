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
    public void recargar(){
        List <Excursion> desdeBD = excursionDAO.listar();
        excursiones.clear();
        excursiones.addAll(desdeBD);
    }
    public List<Excursion> listar(){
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
    public  void registrar(Excursion nueva, boolean responsableEsNuevo) throws ReglaNegocioException {
        if(nueva.getEstado()!= Estado.RESERVADA) {
            throw new ReglaNegocioException("Una excursion nueva siempre se registra en Estado Reservado");
        }
        if(nueva.getFechaSalida().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de salida no puede ser anterior a la de hoy. ");
        }
        if(excursionDAO.existe(nueva.getId())) {
            throw new ReglaNegocioException("La excursion ya existe " + nueva.getId() + ".");
        }
        asegurarResponsable(nueva.getResponsable(),responsableEsNuevo);
            excursionDAO.insertar(nueva);
            recargar();
    }
    public void editar(Excursion nueva, boolean responsableEsNuevo) throws ReglaNegocioException {
        Excursion actual = excursionDAO.buscarPorId(nueva.getId());
        if(actual == null) {
            throw new ReglaNegocioException("La excursion ya no existe " + nueva.getId() + ".");
        }
        if(actual.getEstado() == Estado.EVALUADA) {
            throw new ReglaNegocioException("La excursión " + nueva.getId() + " esta evaluada y no se puede editar. ");
        }
        if(actual.getClass()!=nueva.getClass()) {
            throw new ReglaNegocioException("No se puede cambiar el tipo de Excursion " + nueva.getId() + ".");
        }
        Estado siguiente = actual.getEstado().siguiente();
        boolean quedaIgual = nueva.getEstado() == actual.getEstado();
        boolean pasaAlSiguiente = nueva.getEstado() == siguiente;
        if(!quedaIgual && !pasaAlSiguiente) {
            throw new ReglaNegocioException("El estado solo puede avanzar al siguiente de " + actual.getId() + " solo se puede pasar a " + siguiente + ".");
        }
        asegurarResponsable(nueva.getResponsable(),responsableEsNuevo);
        excursionDAO.actualizar(nueva);
        recargar();
    }
    public Estado avanzarEstado(String id) throws ReglaNegocioException {
        Excursion excursion = excursionDAO.buscarPorId(id);
        if(excursion == null) {
            throw new ReglaNegocioException("La excursion " + id + " ya no existe ");
        }
        Estado siguiente = excursion.getEstado().siguiente();
        if(siguiente == null) {
            throw new ReglaNegocioException("La excursion " + id + " ya esta evaludad; es el ultimo estado y no se puede modificar. ");
        }
        excursion.setEstado(siguiente);
        excursionDAO.actualizar(excursion);
        recargar();
        return siguiente;
    }
    public void eliminar(Excursion excursion) throws ReglaNegocioException {
        eliminar(excursion.getId());
    }
    public void eliminar(String id) throws ReglaNegocioException {
        Excursion excursion = excursionDAO.buscarPorId(id);
        if(excursion == null) {
            throw new ReglaNegocioException("La excursion " + id + " no existe");
        }
        if(excursion.getEstado() == Estado.EVALUADA) {
            throw new ReglaNegocioException("La excursion " + id + " esta evaluada no se puede eliminar.");
        }
        excursionDAO.eliminar(id);
        recargar();
    }
    private boolean coincide(Excursion e, String texto) {
        return e.getId().toLowerCase().contains(texto)
                || e.getResponsable().getNombreCompleto().toLowerCase().contains(texto)
                || e.getResponsable().getDocumento().toLowerCase().contains(texto)
                || e.getResponsable().getPais().toLowerCase().contains(texto);
    }
    private void asegurarResponsable(Responsable responsable, boolean responsableEsNuevo) throws ReglaNegocioException {
        boolean yaExiste = responsableDAO.existe(responsable.getDocumento());
        if(responsableEsNuevo) {
            if (yaExiste) {
                throw new ReglaNegocioException("Ya existe un responsable con el documento; " + responsable.getDocumento() + " Seleccionelo en la lista. ");
            }
            responsableDAO.insertar(responsable);
        } else if (!yaExiste) {
            throw new ReglaNegocioException("El responsable seleccionado no esta registrado. ");
        }
    }


}

