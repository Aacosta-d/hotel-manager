package models;

public class TipoUsuario {

    private int idTipoUsuario;
    private String nombreTipo;
    private String descripcion;

    public TipoUsuario() {
    }

    public TipoUsuario(int idTipoUsuario, String nombreTipo, String descripcion) {
        this.idTipoUsuario = idTipoUsuario;
        this.nombreTipo = nombreTipo;
        this.descripcion = descripcion;
    }

    public int getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public void setIdTipoUsuario(int idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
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
