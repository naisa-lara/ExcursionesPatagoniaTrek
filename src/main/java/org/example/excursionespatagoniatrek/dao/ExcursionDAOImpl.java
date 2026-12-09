package org.example.excursionespatagoniatrek.dao;

import org.example.excursionespatagoniatrek.exception.AccesoDatosException;
import org.example.excursionespatagoniatrek.conexion.ConexionBD;
import org.example.excursionespatagoniatrek.model.*;

import javax.xml.transform.Result;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExcursionDAOImpl implements ExcursionDAO {

    private static final String SELECT_BASE =
            "SELECT e.*, r.nombre_completo, r.pais "
                    + "FROM excursion e JOIN responsable r ON r.documento = e.documento_responsable";

    private static final String SQL_INSERT =
            "INSERT INTO excursion (tipo, fecha_salida, participantes, idioma, estado, documento_responsable,"
                    + "dificultad, distancia_km, embarcacion, duracion_horas, nivel_jinete, id)"
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

    private static final String SQL_UPDATE =
            "UPDATE excursion SET tipo = ?, fecha_salida = ?, participantes = ?, idioma = ?, estado = ?,"
                    + "documento_responsable = ?, dificultad = ?, distancia_km = ?, embarcacion = ?,"
                    + "duracion_horas = ?, nivel_jinete = ? WHERE id = ?";

    @Override
    public void insertar(Excursion e) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            llenarParametros(ps, e);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo guardar la excursion", ex);
        }
    }

    @Override
    public void actualizar(Excursion e) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            llenarParametros(ps, e);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo actualizar la excursion", ex);
        }

    }

    @Override
    public void eliminar(String id) {
        String sql = "DELETE FROM excursion WHERE id= ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo eliminar la excursion", ex);
        }

    }

    @Override
    public Excursion buscarPorId(String id) {
        String sql = SELECT_BASE + "WHERE e.id = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return armarExcursion(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo buscar la excursion", ex);
        }
    }

    @Override
    public boolean existe(String id) {
        String sql = "SELECT 1 FROM excursion WHERE id = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo consultar la excursion", ex);
        }
    }

    @Override
    public List<Excursion> listar() {
        List<Excursion> lista = new ArrayList();
        String sql = SELECT_BASE + "ORDER BY e.id";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(armarExcursion(rs));
            }
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo leer la lista de excursiones.", ex);
        }
        return lista;
    }

    private void llenarParametros(PreparedStatement ps, Excursion e)
            throws SQLException {

        ps.setString(1, e.getCodigoTipo());
        ps.setDate(2, Date.valueOf(e.getFechaSalida()));
        ps.setInt(3, e.getCantidadParticipantes());
        ps.setString(4, e.getIdiomaGuia().name());
        ps.setString(5, e.getEstado().name());
        ps.setString(6, e.getResponsable().getDocumentoIdentidad());

        ps.setNull(7, Types.INTEGER); //DIFICULTAD
        ps.setNull(8, Types.INTEGER); //DISTANCIA_KM
        ps.setNull(9, Types.VARCHAR); //EMBARCACION
        ps.setNull(10, Types.INTEGER); //DURACION_HORAS
        ps.setNull(11, Types.VARCHAR); //NIVEL_JINETE

        if (e instanceof Trekking) {
            Trekking t = (Trekking) e;
            ps.setInt(7, t.getDificultad());
            ps.setInt(8, t.getDistanciaKm());
        } else if (e instanceof Navegacion) {
            Navegacion n = (Navegacion) e;
            ps.setString(9, n.getEmbarcacion().name());
            ps.setInt(10, n.getCantidadHoras());
        } else if (e instanceof Cabalgata) {
            Cabalgata c = (Cabalgata) e;
            ps.setInt(10, c.getDuracionHoras());
            ps.setString(11, c.getNivelJinete().name());
        }
        ps.setString(12, e.getId());
    }

    private Excursion armarExcursion(ResultSet rs) throws SQLException {
        Responsable responsable = new Responsable(
                rs.getString("Documento_responsable"),
                rs.getString("Nombre_completo"),
                rs.getString("Pais"));

        String id = rs.getString("Id");
        String tipo = rs.getString("Tipo");

        java.time.LocalDate fecha = rs.getDate("Fecha_salida").toLocalDate();
        int participantes = rs.getInt("Participantes");
        Estado estado = Estado.valueOf(rs.getString("Estado"));
        Idioma idioma = Idioma.valueOf(rs.getString("Idioma"));

        Excursion excursion;
        if(tipo.equals("TRK")) {
            excursion = new Trekking(id, fecha, participantes, estado, idioma, responsable, rs.getInt("Dificultad"), rs.getInt("Distancia_km"));
        } else if(tipo.equals("NAV")) {
            excursion = new Navegacion(id, fecha, participantes, estado, idioma, responsable, Embarcacion.valueOf(rs.getString("Embarcacion")), rs.getInt("Duracion_horas"));
        } else {
            excursion = new Cabalgata(id, fecha, participantes, estado, idioma, responsable, NivelJinete.valueOf(rs.getString("Nivel_Jinete")), rs.getInt("Duracion_horas"));
        }

        return excursion;
    }
}
