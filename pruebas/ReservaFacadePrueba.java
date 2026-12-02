import com.ritavoley.dao.ReservaDAO;
import com.ritavoley.dto.ReservaDTO;
import com.ritavoley.facade.ReservaFacade;
import java.util.*;
import java.time.*;
import java.time.temporal.TemporalAdjusters;

/** Pruebas sin PostgreSQL: DAO en memoria únicamente para verificar reglas. */
public class ReservaFacadePrueba {
    static class Memoria implements ReservaDAO {
        Map<Long,ReservaDTO> datos=new LinkedHashMap<>();long secuencia=0;
        public long guardar(ReservaDTO r){r.setId(++secuencia);datos.put(r.getId(),r);return r.getId();}
        public List<ReservaDTO> listar(){return new ArrayList<>(datos.values());}
        public Optional<ReservaDTO> buscar(long id){return Optional.ofNullable(datos.get(id));}
        public boolean actualizar(ReservaDTO r){if(!datos.containsKey(r.getId()))return false;datos.put(r.getId(),r);return true;}
        public boolean eliminar(long id){return datos.remove(id)!=null;}
        public boolean existeCruce(String fecha,int inicio,int fin,long excluirId){return datos.values().stream().anyMatch(r->r.getId()!=excluirId && r.getFecha().equals(fecha) && r.getHoraInicio()<fin && r.getHoraFin()>inicio);}
    }
    static void eq(double esperado,double real){if(Math.abs(esperado-real)>0.00001)throw new AssertionError(esperado+" != "+real);}
    static void ok(boolean valor){if(!valor)throw new AssertionError("Condición falsa");}
    public static void main(String[] args)throws Exception{
        ReservaFacade f=new ReservaFacade(new Memoria());
        LocalDate hoy=ReservaFacade.fechaActual();
        LocalDate lunes=hoy.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        String laborable=lunes.toString(), sabado=lunes.plusDays(5).toString(), domingo=lunes.plusDays(6).toString();
        String ayer=hoy.minusDays(1).toString();
        ok(f.cotizar(hoy.toString(),8,9)!=null);
        ok(f.cotizar(hoy.plusDays(1).toString(),8,9)!=null);
        try{f.guardar(null,"Ana",ayer,8,9);throw new AssertionError("Fecha pasada aceptada");}catch(IllegalArgumentException e){ok(e.getMessage().equals("error.datePast"));}
        try{f.disponible(ayer,8,9,0);throw new AssertionError("Consulta pasada aceptada");}catch(IllegalArgumentException e){ok(e.getMessage().equals("error.datePast"));}
        ok(f.listar().isEmpty());
        eq(30,f.cotizar(laborable,8,10).getTotal());
        eq(54,f.cotizar(laborable,8,12).getTotal());
        eq(36,f.cotizar(sabado,8,10).getTotal());
        eq(66,f.cotizar(domingo,8,12).getTotal());
        eq(40.5,f.cotizar(laborable,22,25).getTotal());
        ReservaDTO r=f.guardar(null,"Ana",laborable,8,10);ok(f.buscar(r.getId()).isPresent());ok(f.listar().size()==1);
        ok(!f.disponible(laborable,9,11,0));ok(f.disponible(laborable,9,11,r.getId()));
        try{f.guardar(null,"Rosa",laborable,9,11);throw new AssertionError("Cruce aceptado");}catch(IllegalArgumentException e){ok(e.getMessage().equals("error.overlap"));}
        try{f.cotizar(laborable,12,11);throw new AssertionError("Horas inválidas aceptadas");}catch(IllegalArgumentException e){ok(e.getMessage().equals("error.hours"));}
        try{f.guardar(r.getId(),"Rosa",ayer,8,12);throw new AssertionError("Edición a fecha pasada aceptada");}catch(IllegalArgumentException e){ok(e.getMessage().equals("error.datePast"));}
        ReservaDTO edit=f.guardar(r.getId(),"Rosa",laborable,8,12);eq(54,edit.getTotal());ok(f.listar().size()==1);ok(f.buscar(r.getId()).orElseThrow().getNombreCliente().equals("Rosa"));
        ok(f.eliminar(r.getId()));ok(f.listar().isEmpty());ok(f.disponible(laborable,8,12,0));
        System.out.println("OK: tarifas, madrugada, disponibilidad, validaciones y CRUD con DAO de prueba");
    }
}
