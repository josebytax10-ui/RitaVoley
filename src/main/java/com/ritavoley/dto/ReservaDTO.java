package com.ritavoley.dto;

import com.ritavoley.modelo.Reserva;

/** DTO: datos de la reserva que viajan entre DAO, facade, JSF y API. */
public class ReservaDTO implements java.io.Serializable {
    private long id;
    private final String nombreCliente;
    private final String fecha;
    private final int horaInicio;
    private final int horaFin;
    private final String diaSemana;
    private final double tarifaBase;
    private final double subtotal;
    private final double descuento;
    private final double recargo;
    private final double total;

    public ReservaDTO(long id, String nombreCliente, String fecha, int horaInicio, int horaFin,
                      String diaSemana, double tarifaBase, double subtotal, double descuento,
                      double recargo, double total) {
        this.id = id;
        this.nombreCliente = nombreCliente;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.diaSemana = diaSemana;
        this.tarifaBase = tarifaBase;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.recargo = recargo;
        this.total = total;
    }

    public static ReservaDTO desdeModelo(Reserva r) {
        return new ReservaDTO(0, r.getNombreCliente(), r.getFecha(), r.getHoraInicio(),
                r.getHoraFin(), r.getDiaSemana(), r.getTarifaBase(), r.getSubtotal(),
                r.getDescuento(), r.getRecargo(), r.getTotal());
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNombreCliente() { return nombreCliente; }
    public String getFecha() { return fecha; }
    public int getHoraInicio() { return horaInicio; }
    public int getHoraFin() { return horaFin; }
    public String getDiaSemana() { return diaSemana; }
    public double getTarifaBase() { return tarifaBase; }
    public double getSubtotal() { return subtotal; }
    public double getDescuento() { return descuento; }
    public double getRecargo() { return recargo; }
    public double getTotal() { return total; }
    public int getCantidadHoras() { return horaFin - horaInicio; }
    public String getHoraInicioTexto() { return formatearHora(horaInicio); }
    public String getHoraFinTexto() { return formatearHora(horaFin); }
    private static String formatearHora(int h) {
        return String.format("%02d:00%s", h % 24, h >= 24 ? " (día siguiente)" : "");
    }
}
