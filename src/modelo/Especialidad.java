/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author elias
 */
public class Especialidad {
    private int idEspecialidad;
    private String nombre;
    
    public Especialidad(int idEspecialidad, String nombre){
        this.idEspecialidad = idEspecialidad;
        this.nombre = nombre;      
    }

    public int getIdEspecialidad() {
        return idEspecialidad;
    }

    public void setIdEspecialidad(int idEspecialidad) {
        this.idEspecialidad = idEspecialidad;
    }
    
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    // para que JComboBox solo vea el nombre
    @Override
    public String toString(){
        return nombre;
    }
}
