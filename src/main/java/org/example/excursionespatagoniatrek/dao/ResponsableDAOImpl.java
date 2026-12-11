package org.example.excursionespatagoniatrek.dao;

import org.example.excursionespatagoniatrek.conexion.ConexionBD;
import org.example.excursionespatagoniatrek.exception.AccesoDatosException;
import org.example.excursionespatagoniatrek.model.Responsable;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResponsableDAOImpl implements ResponsableDAO {

    @Override
    public void insertar(Responsable r) {
        String sql = "INSERT INTO responsable (documento, nombre_completo, pais) VALUES (?,?,?)";
        try(Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getDocumentoIdentidad());
            ps.setString(2, r.getNombreCompleto());
            ps.setString(3, r.getPais());
            ps.executeUpdate();
            int filas = ps.executeUpdate();
            if (filas == 0){
                throw new SQLException("Error al insertar responsable");
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el responsable.", e);
        }
    }

    @Override
    public boolean existe(String documento) {
        String sql = "SELECT 1 FROM responsable WHERE documento = ?";
        try(Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documento);
            try(ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar al responsable.", e);
        }
    }

    @Override
    public List<Responsable> listar() {
        List<Responsable> lista = new ArrayList<>();
        String sql = "SELECT documento, nombre_completo, pais FROM responsable ORDER BY nombre_completo";
        try(Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Responsable(
                        rs.getString("documento"),
                        rs.getString("nombre_completo"),
                        rs.getString("pais")));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo leer la lista de Responsables.", e);
        }
        return lista;
    }
}
