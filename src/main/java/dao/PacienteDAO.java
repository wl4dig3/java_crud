package dao;

import config.ConexionDB;
import model.Paciente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    public List<Paciente> listarTodos() throws SQLException {
        List<Paciente> lista = new ArrayList<>();
        String sql = "SELECT id, rut, nombre, apellido, apellido_materno, \"dirección\", telefono FROM pacientes ORDER BY id DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Paciente p = new Paciente();
                p.setId(rs.getInt("id"));
                p.setRut(rs.getString("rut"));
                p.setNombre(rs.getString("nombre"));
                p.setApellido(rs.getString("apellido"));
                p.setApellido_materno(rs.getString("apellido_materno"));
                p.setDireccion(rs.getString("dirección"));
                p.setTelefono(rs.getString("telefono"));
                lista.add(p);
            }
        }
        return lista;
    }

    public void insertar(Paciente p) throws SQLException {
        String sql = "INSERT INTO pacientes (rut, nombre, apellido, apellido_materno, \"dirección\", telefono) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellido());
            ps.setString(4, p.getApellido_materno());
            ps.setString(5, p.getDireccion());
            ps.setString(6, p.getTelefono().isEmpty() ? null : p.getTelefono());
            ps.executeUpdate();
        }
    }

    public boolean actualizar(int id, Paciente p) throws SQLException {
        String sql = "UPDATE pacientes SET nombre = ?, apellido = ?, apellido_materno = ?, \"dirección\" = ?, telefono = ? WHERE id = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellido());
            ps.setString(3, p.getApellido_materno());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getTelefono().isEmpty() ? null : p.getTelefono());
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM pacientes WHERE id = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
