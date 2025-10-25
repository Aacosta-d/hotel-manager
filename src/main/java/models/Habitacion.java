/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

public class Habitacion {

    private int idHabitacion;
    private String numeroHabitacion;
    private int idTipoHabitacion;

    public Habitacion() {
    }

    public Habitacion(int idHabitacion, String numeroHabitacion, int idTipoHabitacion) {
        this.idHabitacion = idHabitacion;
        this.numeroHabitacion = numeroHabitacion;
        this.idTipoHabitacion = idTipoHabitacion;
    }

    public Habitacion(String numeroHabitacion, int idTipoHabitacion) {
        this.numeroHabitacion = numeroHabitacion;
        this.idTipoHabitacion = idTipoHabitacion;
    }

    public int getIdHabitacion() {
        return idHabitacion;
    }

    public void setIdHabitacion(int idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

    public String getNumeroHabitacion() {
        return numeroHabitacion;
    }

    public void setNumeroHabitacion(String numeroHabitacion) {
        this.numeroHabitacion = numeroHabitacion;
    }

    public int getIdTipoHabitacion() {
        return idTipoHabitacion;
    }

    public void setIdTipoHabitacion(int idTipoHabitacion) {
        this.idTipoHabitacion = idTipoHabitacion;
    }

    @Override
    public String toString() {
        return "Habitación " + numeroHabitacion;
    }
}
