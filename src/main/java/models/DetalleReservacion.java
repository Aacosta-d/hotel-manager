/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

public class DetalleReservacion {

    private int idDetalle;
    private int idReservacion;
    private int idHabitacion;

    public DetalleReservacion() {
    }

    public DetalleReservacion(int idDetalle, int idReservacion, int idHabitacion) {
        this.idDetalle = idDetalle;
        this.idReservacion = idReservacion;
        this.idHabitacion = idHabitacion;
    }

    public DetalleReservacion(int idReservacion, int idHabitacion) {

        this.idReservacion = idReservacion;
        this.idHabitacion = idHabitacion;
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getIdReservacion() {
        return idReservacion;
    }

    public void setIdReservacion(int idReservacion) {
        this.idReservacion = idReservacion;
    }

    public int getIdHabitacion() {
        return idHabitacion;
    }

    public void setIdHabitacion(int idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

    @Override
    public String toString() {
        return "Detalle #" + idDetalle;
    }
}
