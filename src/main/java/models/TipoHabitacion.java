/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

public class TipoHabitacion {

    private int idTipoHabitacion;
    private String nombreTipo;
    private int capacidadMaxima;
    private double precioBase;
    private String descripcion;

    public TipoHabitacion() {
    }

    public TipoHabitacion(int idTipoHabitacion, String nombreTipo, int capacidadMaxima, double precioBase, String descripcion) {
        this.idTipoHabitacion = idTipoHabitacion;
        this.nombreTipo = nombreTipo;
        this.capacidadMaxima = capacidadMaxima;
        this.precioBase = precioBase;
        this.descripcion = descripcion;
    }

    public TipoHabitacion(String nombreTipo, int capacidadMaxima, double precioBase, String descripcion) {
        this.nombreTipo = nombreTipo;
        this.capacidadMaxima = capacidadMaxima;
        this.precioBase = precioBase;
        this.descripcion = descripcion;
    }

    public int getIdTipoHabitacion() {
        return idTipoHabitacion;
    }

    public void setIdTipoHabitacion(int idTipoHabitacion) {
        this.idTipoHabitacion = idTipoHabitacion;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return nombreTipo;
    }
}
