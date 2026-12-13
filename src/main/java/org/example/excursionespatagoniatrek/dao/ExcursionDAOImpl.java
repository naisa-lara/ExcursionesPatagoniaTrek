package org.example.excursionespatagoniatrek.dao;

import org.example.excursionespatagoniatrek.exception.AccesoDatosException;
import org.example.excursionespatagoniatrek.conexion.ConexionBD;
import org.example.excursionespatagoniatrek.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExcursionDAOImpl implements ExcursionDAO {

    private static final String SELECT_BASE =
            "SELECT e.id, e.fecha_salida, e.participantes, e.idioma, e.estado, e.documento_responsable, "
                    + "r.nombre_completo, r.pais, "
                    + "t.id AS trk_id, t.dificultad, t.distancia_km, "
                    + "n.id AS nav_id, n.embarcacion, n.duracion_horas AS nav_horas, "
                    + "c.id AS cab_id, c.nivel_jinete, c.duracion_horas AS cab_horas "
                    + "FROM excursion e "
                    + "JOIN responsable r ON r.documento = e.documento_responsable "
                    + "LEFT JOIN trekking t ON t.id = e.id "
                    + "LEFT JOIN navegacion n ON n.id = e.id "
                    + "LEFT JOIN cabalgata c ON c.id = e.id ";

    @Override
    public void insertar(Excursion e) {
        Connection con = null;
        try {
            con = ConexionBD.obtener();
            con.setAutoCommit(false);
            insertarBase(con, e);
            insertarEspecifico(con, e);
            con.commit();
        } catch (SQLException ex) {
            deshacer(con);
            throw new AccesoDatosException("No se ha podido insertar el excursion", ex);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public void actualizar(Excursion e) {
        Connection con = null;
        try {
            con = ConexionBD.obtener();
            con.setAutoCommit(false);
            actualizarBase(con, e);
            actualizarEspecifico(con, e);
            con.commit();
        } catch (SQLException ex) {
            deshacer(con);
            throw new AccesoDatosException("No se pudo actualizar el excursion", ex);
        } catch (AccesoDatosException ex) {
            deshacer(con);
            throw ex;
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public void eliminar(String id) {
        String sql = "DELETE FROM excursion WHERE id=?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            verificarFilas(ps.executeUpdate(), "No se elimino la excursion " + id + ": no existe ");
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo eliminar el excursion ", ex);
        }
    }

    @Override
    public Excursion buscarPorId(String id) {
        String sql = SELECT_BASE + "WHERE e.id=?";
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
        String sql = "SELECT * FROM excursion WHERE id=?";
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
        List<Excursion> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY e.id";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(armarExcursion(rs));
            }
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo leer la lista de las excursiones", ex);
        }
        return lista;
    }

    private void insertarBase(Connection con, Excursion e) throws SQLException {
        String sql = "INSERT INTO excursion (id, fecha_salida, participantes, idioma, estado, documento_responsable)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getId());
            ps.setDate(2, Date.valueOf(e.getFechaSalida()));
            ps.setInt(3, e.getCantidadParticipantes());
            ps.setString(4, e.getIdiomaGuia().name());
            ps.setString(5, e.getEstado().name());
            ps.setString(6, e.getResponsable().getDocumento());
            verificarFilas(ps.executeUpdate(), "No se guardo la excursion" + e.getId() + ".");
        }
    }

    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.out.println("No se pudo deshacer: " + e.getMessage());
            }
        }
    }

    private void verificarFilas(int filas, String mensaje) {
        if (filas == 0) {
            throw new AccesoDatosException(mensaje, null);
        }
    }

    private void insertarEspecifico(Connection con, Excursion e) throws SQLException {
        if (e instanceof Trekking) {
            Trekking t = (Trekking) e;
            String sql = "INSERT INTO trekking (id, dificultad, distancia_km) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, t.getId());
                ps.setInt(2, t.getDificultad());
                ps.setInt(3, t.getDistanciaKm());
                verificarFilas(ps.executeUpdate(), "No se guardo el trekking " + t.getId() + ".");
            }
        } else if (e instanceof Navegacion) {
            Navegacion n = (Navegacion) e;
            String sql = "INSERT INTO navegacion (id, embarcacion, duracion_horas) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, n.getId());
                ps.setString(2, n.getEmbarcacion().name());
                ps.setInt(3, n.getCantidadHoras());
                verificarFilas(ps.executeUpdate(), "No se guardó la navegación " + n.getId());
            }
        } else if (e instanceof Cabalgata) {
            Cabalgata c = (Cabalgata) e;
            String sql = "INSERT INTO cabalgata (id, nivel_jinete, duracion_horas) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, c.getId());
                ps.setString(2, c.getNivelJinete().name());
                ps.setInt(3, c.getDuracionHoras());
                verificarFilas(ps.executeUpdate(), "No se guardó la cabalgata " + c.getId());
            }
        }
    }
    private Excursion armarExcursion(ResultSet rs) throws SQLException {
        Responsable r = new Responsable(rs.getString("documento_responsable"),
                rs.getString("nombre_completo"), rs.getString("pais"));
        String id = rs.getString("id");
        LocalDate fecha = rs.getDate("fecha_salida").toLocalDate();
        int participantes = rs.getInt("participantes");
        Estado estado = Estado.valueOf(rs.getString("estado"));
        Idioma idioma = Idioma.valueOf(rs.getString("idioma"));

        if (rs.getString("trk_id") != null) {
            return new Trekking(id, fecha, participantes, estado, idioma, r,
                    rs.getInt("dificultad"), rs.getInt("distancia_km"));
        }
        if (rs.getString("nav_id") != null) {
            return new Navegacion(id, fecha, participantes, estado, idioma, r,
                    Embarcacion.valueOf(rs.getString("embarcacion")), rs.getInt("nav_horas"));
        }
        if (rs.getString("cab_id") == null) {
            throw new AccesoDatosException(
                    "La excursión " + id + " no tiene sus datos de detalle en MySQL.", null);
        }
        return new Cabalgata(id, fecha, participantes, estado, idioma, r,
                NivelJinete.valueOf(rs.getString("nivel_jinete")), rs.getInt("cab_horas"));
    }
    private void actualizarBase(Connection con, Excursion e) throws SQLException {
        String sql = "UPDATE excursion SET fecha_salida=?, participantes=?, idioma=?, estado=?, "
                + "documento_responsable=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(e.getFechaSalida()));
            ps.setInt(2, e.getCantidadParticipantes());
            ps.setString(3, e.getIdiomaGuia().name());
            ps.setString(4, e.getEstado().name());
            ps.setString(5, e.getResponsable().getDocumento());
            ps.setString(6, e.getId());
            verificarFilas(ps.executeUpdate(), "No se actualizo la excursion " + e.getId() + ".");
        }
    }

    private void actualizarEspecifico(Connection con, Excursion e) throws SQLException {
        if (e instanceof Trekking) {
            Trekking t = (Trekking) e;
            String sql = "UPDATE trekking SET dificultad=?, distancia_km=? WHERE id=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, t.getDificultad());
                ps.setInt(2, t.getDistanciaKm());
                ps.setString(3, t.getId());
                verificarFilas(ps.executeUpdate(), "No se actualizo el trekking " + t.getId() + ".");
            }
        } else if (e instanceof Navegacion) {
        } else if (e instanceof Cabalgata) {
        }
    }

}
