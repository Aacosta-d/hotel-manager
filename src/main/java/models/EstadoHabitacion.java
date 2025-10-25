/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.Date;

public class EstadoHabitacion {

    private int idEstado;
    private int idHabitacion;
    private Date fecha;
    private String estado;

    public EstadoHabitacion() {
    }

    public EstadoHabitacion(int idEstado, int idHabitacion, Date fecha, String estado) {
        this.idEstado = idEstado;
        this.idHabitacion = idHabitacion;
        this.fecha = fecha;
        this.estado = estado;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(int idEstado) {
        this.idEstado = idEstado;
    }

    public int getIdHabitacion() {
        return idHabitacion;
    }

    public void setIdHabitacion(int idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Estado: " + estado + " - Fecha: " + fecha;
    }
}
