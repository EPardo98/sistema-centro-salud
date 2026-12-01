/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.util.List;
import modelo.Doctor;
import modelo.Especialidad;
import servicio.DoctorService;

/**
 *
 * @author elias
 */
public class DoctorController {
    private final DoctorService servicio;
    
    public DoctorController(){
        this.servicio = new DoctorService();
    }
    
    public Doctor registrarDoctor(String dni, String nombres, String apellidos,
            String telefono, Especialidad especialidad){
        
        return servicio.registrarDoctor(dni, nombres, apellidos, telefono, 
                especialidad);
    }
    
    public List<Doctor> obtenerDoctores(){
        return servicio.obtenerDoctores();
    }
}
