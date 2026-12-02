package com.ritavoley.facade;
import com.ritavoley.dao.*;
import com.ritavoley.dto.ReservaDTO;
import com.ritavoley.modelo.Reserva;
import java.sql.SQLException;
import java.time.*;
import java.util.*;

/** Reglas de negocio compartidas por JSF y la API REST. */
public class ReservaFacade {
    private final ReservaDAO dao;
    private static final Object LOCK = new Object();
    public ReservaFacade() { this(new ReservaJdbcDAO()); }
    public ReservaFacade(ReservaDAO dao) { this.dao=dao; }
    public static LocalDate fechaActual() { return LocalDate.now(ZoneId.of("America/Lima")); }
    public ReservaDTO cotizar(String fecha,Integer inicio,Integer fin) {
        LocalDate dia;
        try { dia=LocalDate.parse(fecha); } catch(RuntimeException e) { throw new IllegalArgumentException("error.date"); }
        if(dia.isBefore(fechaActual())) throw new IllegalArgumentException("error.datePast");
        if(inicio==null || fin==null || inicio<8 || inicio>=27 || fin>27 || fin<=inicio) throw new IllegalArgumentException("error.hours");
        Reserva r=new Reserva(); r.setFecha(dia.toString()); r.setHoraInicio(inicio); r.setHoraFin(fin); r.setValido(true);
        r.setSubtotal((fin-inicio)*15.0); r.setDescuento(fin-inicio>=3?r.getSubtotal()*0.10:0);
        DayOfWeek d=dia.getDayOfWeek(); r.setRecargo(d==DayOfWeek.SATURDAY||d==DayOfWeek.SUNDAY?r.getSubtotal()*0.20:0);
        r.setTotal(r.getSubtotal()-r.getDescuento()+r.getRecargo());
        r.setDiaSemana(new String[]{"LUNES","MARTES","MIÉRCOLES","JUEVES","VIERNES","SÁBADO","DOMINGO"}[d.getValue()-1]);
        return ReservaDTO.desdeModelo(r);
    }
    public boolean disponible(String fecha,Integer inicio,Integer fin,long excluirId) throws SQLException {
        ReservaDTO r=cotizar(fecha,inicio,fin); return !dao.existeCruce(r.getFecha(),r.getHoraInicio(),r.getHoraFin(),excluirId);
    }
    public ReservaDTO guardar(Long id,String nombre,String fecha,Integer inicio,Integer fin) throws SQLException {
        if(nombre==null || nombre.trim().isEmpty() || nombre.trim().length()>100) throw new IllegalArgumentException("error.name");
        ReservaDTO c=cotizar(fecha,inicio,fin);
        ReservaDTO r=new ReservaDTO(id==null?0:id,nombre.trim(),c.getFecha(),c.getHoraInicio(),c.getHoraFin(),c.getDiaSemana(),c.getTarifaBase(),c.getSubtotal(),c.getDescuento(),c.getRecargo(),c.getTotal());
        synchronized(LOCK) {
            if(!disponible(fecha,inicio,fin,r.getId())) throw new IllegalArgumentException("error.overlap");
            if(id==null) r.setId(dao.guardar(r)); else if(!dao.actualizar(r)) throw new IllegalArgumentException("error.missing");
        } return r;
    }
    public List<ReservaDTO> listar() throws SQLException { return dao.listar(); }
    public Optional<ReservaDTO> buscar(long id) throws SQLException { return dao.buscar(id); }
    public boolean eliminar(long id) throws SQLException { synchronized(LOCK) { return dao.eliminar(id); } }
}
