package com.ritavoley.controller;
import com.ritavoley.dto.ReservaDTO;
import com.ritavoley.facade.ReservaFacade;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.view.ViewScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.IntStream;
import java.util.logging.*;

@Named @ViewScoped
public class ReservaBean implements Serializable {
    private Long id;
    private String nombreCliente,fecha=ReservaFacade.fechaActual().toString();
    private Integer horaInicio=8,horaFin=9;
    private boolean listaCargada;
    private boolean edicionValida=true;
    private ReservaDTO resultado;
    private List<ReservaDTO> reservas=List.of();
    private static final Logger LOG=Logger.getLogger(ReservaBean.class.getName());
    private ReservaFacade facade(){return new ReservaFacade();}
    private Long idSolicitado(){
        String valor=FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("id");
        if(valor==null)return null;
        try {long n=Long.parseLong(valor);if(n>0)return n;}catch(NumberFormatException ignored){}
        throw new IllegalArgumentException("error.missing");
    }
    public String cargarEdicion(){
        try {id=idSolicitado();}catch(IllegalArgumentException e){edicionValida=false;Mensajes.mostrar(FacesMessage.SEVERITY_ERROR,e.getMessage());return null;}
        if(id==null)return null;
        try { ReservaDTO r=facade().buscar(id).orElse(null);
            if(r==null){edicionValida=false;Mensajes.mostrar(FacesMessage.SEVERITY_ERROR,"error.missing");return null;}
            nombreCliente=r.getNombreCliente();fecha=r.getFecha();horaInicio=r.getHoraInicio();horaFin=r.getHoraFin();
        } catch(SQLException e){edicionValida=false;errorBD(e);}
        return null;
    }
    public String cargarLista(){
        try {reservas=facade().listar();listaCargada=true;} catch(SQLException e){listaCargada=false;errorBD(e);}
        return null;
    }
    public String cargarResultado(){
        try {id=idSolicitado();}catch(IllegalArgumentException e){Mensajes.mostrar(FacesMessage.SEVERITY_ERROR,e.getMessage());return null;}
        if(id==null){Mensajes.mostrar(FacesMessage.SEVERITY_ERROR,"error.missing");return null;}
        try {resultado=facade().buscar(id).orElse(null);if(resultado==null)Mensajes.mostrar(FacesMessage.SEVERITY_ERROR,"error.missing");}
        catch(SQLException e){errorBD(e);}
        return null;
    }
    public String guardar(){
        if(!edicionValida)return null;
        try {ReservaDTO r=facade().guardar(id,nombreCliente,fecha,horaInicio,horaFin);return "/resultado?faces-redirect=true&id="+r.getId();}
        catch(IllegalArgumentException e){Mensajes.mostrar(FacesMessage.SEVERITY_ERROR,e.getMessage());}
        catch(SQLException e){errorBD(e);} return null;
    }
    public String eliminar(long codigo){
        try {boolean eliminado=facade().eliminar(codigo);Mensajes.mostrar(eliminado?FacesMessage.SEVERITY_INFO:FacesMessage.SEVERITY_ERROR,eliminado?"success.deleted":"error.missing");cargarLista();}
        catch(SQLException e){errorBD(e);}
        return null;
    }
    private void errorBD(SQLException e){LOG.log(Level.SEVERE,"PostgreSQL",e);Mensajes.mostrar(FacesMessage.SEVERITY_ERROR,"error.db");}
    public List<Integer> getHorasInicio(){return IntStream.rangeClosed(8,26).boxed().toList();}
    public List<Integer> getHorasFin(){return IntStream.rangeClosed(9,27).boxed().toList();}
    public String hora(int h){return String.format("%02d:00%s",h%24,h>=24?" (+1)":"");}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getNombreCliente(){return nombreCliente;} public void setNombreCliente(String v){nombreCliente=v;}
    public String getFechaMinima(){return ReservaFacade.fechaActual().toString();}
    public String getFecha(){return fecha;} public void setFecha(String v){fecha=v;}
    public Integer getHoraInicio(){return horaInicio;} public void setHoraInicio(Integer v){horaInicio=v;}
    public Integer getHoraFin(){return horaFin;} public void setHoraFin(Integer v){horaFin=v;}
    public List<ReservaDTO> getReservas(){return reservas;}
    public boolean isListaCargada(){return listaCargada;}
    public boolean isEdicionValida(){return edicionValida;}
    public ReservaDTO getResultado(){return resultado;}
}
