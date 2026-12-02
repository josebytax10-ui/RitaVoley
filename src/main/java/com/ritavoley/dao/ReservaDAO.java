package com.ritavoley.dao;
import com.ritavoley.dto.ReservaDTO;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
public interface ReservaDAO {
    long guardar(ReservaDTO reserva) throws SQLException;
    List<ReservaDTO> listar() throws SQLException;
    Optional<ReservaDTO> buscar(long id) throws SQLException;
    boolean actualizar(ReservaDTO reserva) throws SQLException;
    boolean eliminar(long id) throws SQLException;
    boolean existeCruce(String fecha, int horaInicio, int horaFin, long excluirId) throws SQLException;
}
