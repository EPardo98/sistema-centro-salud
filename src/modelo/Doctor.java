/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author elias
 */
public class Doctor extends Persona {
    
    private String codigo;
    private Especialidad especialidad;

    public Doctor(String codigo, Especialidad especialidad, String dni, String nombres, String apellidos, String telefono) {
        super(dni, nombres, apellidos, telefono);
        this.codigo = codigo;
        this.especialidad = especialidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }
    
    
    
    @Override
    public String obtenerResumen() {
        String nombreEspecialidad = (especialidad != null) ? especialidad.getNombre() : "Sin especialidad";
        return codigo + " - Dr(a). " + getNombreCompleto() + " (" + nombreEspecialidad + ")";
    }
    
    @Override
    public String toString(){
        return obtenerResumen();
    }
}
