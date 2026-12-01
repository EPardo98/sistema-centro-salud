/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.util.List;
import modelo.Especialidad;
import servicio.EspecialidadService;

/**
 *
 * @author elias
 */
public class EspecialidadController {
    
    private final EspecialidadService servicio;
    
    public EspecialidadController(){
        this.servicio = new EspecialidadService();
    }
    
    public Especialidad registrarEspecialidad(String nombre){
        return servicio.registrarEspecialidad(nombre);
    }
    
    public List<Especialidad> obtenerEspecialidades(){
        return servicio.obtenerEspecialidades();
    }
}
