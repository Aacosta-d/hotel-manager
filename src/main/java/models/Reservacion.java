package models;

import java.sql.Timestamp;
import java.util.Date;

public class Reservacion {

    private int idReservacion;
    private int idUsuario;
    private Date fechaInicio;
    private Date fechaFin;
    private int numeroPersonas;
    private Timestamp fechaReservacion;
    private double total;
    private String estado;

    public Reservacion() {
    }

    public Reservacion(int idReservacion, int idUsuario, Timestamp fechaReservacion, Date fechaInicio, Date fechaFin,
            int numeroPersonas, String estado, double total) {
        this.idReservacion = idReservacion;
        this.idUsuario = idUsuario;
        this.fechaReservacion = fechaReservacion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.numeroPersonas = numeroPersonas;
        this.estado = estado;
        this.total = total;
    }

    public int getIdReservacion() {
        return idReservacion;
    }

    public void setIdReservacion(int idReservacion) {
        this.idReservacion = idReservacion;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getNumeroPersonas() {
        return numeroPersonas;
    }

    public void setNumeroPersonas(int numeroPersonas) {
        this.numeroPersonas = numeroPersonas;
    }

    public Timestamp getFechaReservacion() {
        return fechaReservacion;
    }

    public void setFechaReservacion(Timestamp fechaReservacion) {
        this.fechaReservacion = fechaReservacion;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Reservación #" + idReservacion;
    }
}
