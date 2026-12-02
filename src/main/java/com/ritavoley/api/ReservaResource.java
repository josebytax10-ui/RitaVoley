package com.ritavoley.api;
import com.ritavoley.dto.ReservaDTO;
import com.ritavoley.facade.ReservaFacade;
import jakarta.json.Json;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.sql.SQLException;
import java.util.logging.*;
@Path("/reservas") @Produces(MediaType.APPLICATION_JSON)
public class ReservaResource {
    private final ReservaFacade facade=new ReservaFacade();
    @GET @Path("/disponibilidad")
    public Response consultar(@QueryParam("fecha") String fecha,@QueryParam("inicio") String inicio,@QueryParam("fin") String fin,@DefaultValue("0") @QueryParam("excluirId") long excluirId){
        try {
            int i=Integer.parseInt(inicio),f=Integer.parseInt(fin);
            ReservaDTO r=facade.cotizar(fecha,i,f);
            boolean disponible=facade.disponible(fecha,i,f,excluirId);
            return Response.ok(Json.createObjectBuilder().add("disponible",disponible).add("fecha",r.getFecha()).add("horaInicio",i).add("horaFin",f).add("horas",r.getCantidadHoras()).add("tarifa",r.getTarifaBase()).add("subtotal",r.getSubtotal()).add("descuento",r.getDescuento()).add("recargo",r.getRecargo()).add("total",r.getTotal()).add("moneda","PEN").build()).header("Cache-Control","no-store").build();
        } catch(IllegalArgumentException e){return Response.status(400).entity(Json.createObjectBuilder().add("error","error.datePast".equals(e.getMessage())?"PAST_DATE":"INVALID_INPUT").build()).build();}
        catch(SQLException e){Logger.getLogger(getClass().getName()).log(Level.SEVERE,"PostgreSQL",e);return Response.status(503).entity(Json.createObjectBuilder().add("error","DATABASE_UNAVAILABLE").build()).build();}
    }
}
