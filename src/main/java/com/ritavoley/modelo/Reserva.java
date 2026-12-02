package com.ritavoley.modelo;

/**
 * Modelo que representa una reserva de la cancha "Rita Voley".
 * Guarda los datos ingresados por el cliente y el resultado
 * del calculo aplicado por las reglas de negocio de ReservaFacade.
 */
public class Reserva {

    private String nombreCliente;
    private String fecha;        // formato yyyy-MM-dd
    private int horaInicio;      // 8 - 26
    private int horaFin;         // 9 - 27
    private String diaSemana;    // ej: SABADO, DOMINGO, LUNES...

    private double tarifaBase;
    private double subtotal;
    private double descuento;
    private double recargo;
    private double total;

    private boolean valido;
    private String mensajeError;

    public Reserva() {
        this.tarifaBase = 15.0; // S/ 15.00 por hora (tarifa base del local)
    }

    // ------- Getters y Setters -------

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(int horaInicio) {
        this.horaInicio = horaInicio;
    }

    public int getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(int horaFin) {
        this.horaFin = horaFin;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public double getTarifaBase() {
        return tarifaBase;
    }

    public int getCantidadHoras() {
        return horaFin - horaInicio;
    }

    /**
     * Convierte una hora en numeracion extendida (8..27) a texto legible.
     * Las horas mayores a 23 representan la madrugada del dia siguiente:
     * 24 -> "00:00 (día siguiente)", 25 -> "01:00 (día siguiente)", etc.
     */
    private String formatearHora(int horaExtendida) {
        int horaReal = horaExtendida % 24;
        String texto = String.format("%02d:00", horaReal);
        if (horaExtendida > 23) {
            texto += " (día siguiente)";
        }
        return texto;
    }

    public String getHoraInicioTexto() {
        return formatearHora(horaInicio);
    }

    public String getHoraFinTexto() {
        return formatearHora(horaFin);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    public double getRecargo() {
        return recargo;
    }

    public void setRecargo(double recargo) {
        this.recargo = recargo;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public boolean isValido() {
        return valido;
    }

    public void setValido(boolean valido) {
        this.valido = valido;
    }

    public String getMensajeError() {
        return mensajeError;
    }

    public void setMensajeError(String mensajeError) {
        this.mensajeError = mensajeError;
    }
}
