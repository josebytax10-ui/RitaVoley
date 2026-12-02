package com.ritavoley.dao;
import com.ritavoley.dto.ReservaDTO;
import java.sql.*;
import java.util.*;

/** Persistencia PostgreSQL; todos los valores se envían como parámetros. */
public class ReservaJdbcDAO implements ReservaDAO {
    private static final String COLUMNAS = "id,nombre_cliente,fecha,hora_inicio,hora_fin,dia_semana,tarifa_base,subtotal,descuento,recargo,total";
    private static String config(String nombre, String defecto) {
        return System.getProperty(nombre, System.getenv().getOrDefault(nombre, defecto));
    }
    private Connection abrir() throws SQLException {
        try { Class.forName("org.postgresql.Driver"); }
        catch (ClassNotFoundException e) { throw new SQLException("PostgreSQL JDBC driver missing", e); }
        return DriverManager.getConnection(config("RITAVOLEY_DB_URL", "jdbc:postgresql://localhost:5432/bd_ritavoley"),
            config("RITAVOLEY_DB_USER", "postgres"), config("RITAVOLEY_DB_PASSWORD", ""));
    }
    private void parametros(PreparedStatement ps, ReservaDTO r) throws SQLException {
        ps.setString(1,r.getNombreCliente()); ps.setDate(2,java.sql.Date.valueOf(r.getFecha()));
        ps.setInt(3,r.getHoraInicio()); ps.setInt(4,r.getHoraFin()); ps.setString(5,r.getDiaSemana());
        ps.setDouble(6,r.getTarifaBase()); ps.setDouble(7,r.getSubtotal()); ps.setDouble(8,r.getDescuento());
        ps.setDouble(9,r.getRecargo()); ps.setDouble(10,r.getTotal());
    }
    private ReservaDTO leer(ResultSet rs) throws SQLException {
        return new ReservaDTO(rs.getLong("id"),rs.getString("nombre_cliente"),rs.getDate("fecha").toString(),
            rs.getInt("hora_inicio"),rs.getInt("hora_fin"),rs.getString("dia_semana"),rs.getDouble("tarifa_base"),
            rs.getDouble("subtotal"),rs.getDouble("descuento"),rs.getDouble("recargo"),rs.getDouble("total"));
    }
    public long guardar(ReservaDTO r) throws SQLException {
        String sql="INSERT INTO reservas (nombre_cliente,fecha,hora_inicio,hora_fin,dia_semana,tarifa_base,subtotal,descuento,recargo,total) VALUES (?,?,?,?,?,?,?,?,?,?) RETURNING id";
        try(Connection c=abrir(); PreparedStatement ps=c.prepareStatement(sql)) {
            parametros(ps,r); try(ResultSet rs=ps.executeQuery()) { if(rs.next()) return rs.getLong(1); }
            throw new SQLException("Missing generated ID");
        }
    }
    public List<ReservaDTO> listar() throws SQLException {
        List<ReservaDTO> lista=new ArrayList<>();
        try(Connection c=abrir(); PreparedStatement ps=c.prepareStatement("SELECT "+COLUMNAS+" FROM reservas ORDER BY fecha DESC,hora_inicio,id"); ResultSet rs=ps.executeQuery()) {
            while(rs.next()) lista.add(leer(rs));
        } return lista;
    }
    public Optional<ReservaDTO> buscar(long id) throws SQLException {
        try(Connection c=abrir(); PreparedStatement ps=c.prepareStatement("SELECT "+COLUMNAS+" FROM reservas WHERE id=?")) {
            ps.setLong(1,id); try(ResultSet rs=ps.executeQuery()) { return rs.next()?Optional.of(leer(rs)):Optional.empty(); }
        }
    }
    public boolean actualizar(ReservaDTO r) throws SQLException {
        String sql="UPDATE reservas SET nombre_cliente=?,fecha=?,hora_inicio=?,hora_fin=?,dia_semana=?,tarifa_base=?,subtotal=?,descuento=?,recargo=?,total=? WHERE id=?";
        try(Connection c=abrir(); PreparedStatement ps=c.prepareStatement(sql)) { parametros(ps,r); ps.setLong(11,r.getId()); return ps.executeUpdate()==1; }
    }
    public boolean eliminar(long id) throws SQLException {
        try(Connection c=abrir(); PreparedStatement ps=c.prepareStatement("DELETE FROM reservas WHERE id=?")) { ps.setLong(1,id); return ps.executeUpdate()==1; }
    }
    public boolean existeCruce(String fecha,int inicio,int fin,long excluirId) throws SQLException {
        try(Connection c=abrir(); PreparedStatement ps=c.prepareStatement("SELECT 1 FROM reservas WHERE fecha=? AND hora_inicio<? AND hora_fin>? AND id<>? LIMIT 1")) {
            ps.setDate(1,java.sql.Date.valueOf(fecha)); ps.setInt(2,fin); ps.setInt(3,inicio); ps.setLong(4,excluirId);
            try(ResultSet rs=ps.executeQuery()) { return rs.next(); }
        }
    }
}
