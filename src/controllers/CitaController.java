/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import modelo.Cita;
import modelo.Doctor;
import modelo.Paciente;
import servicio.CitaService;

/**
 *
 * @author elias
 */
public class CitaController {
    private final CitaService servicio;
    
    public CitaController(){
        this.servicio = new CitaService();
    }
    
    public Cita programarCita(Paciente paciente, Doctor doctor,
            LocalDate fecha, LocalTime hora, String motivo, String prioridad) {
        return servicio.programarCita(paciente, doctor, fecha, hora, motivo, 
                prioridad);
    }
    
    public void cancelarCita(String codigoCita){
        servicio.cancelarCita(codigoCita);
    }
    
    public List<Cita> obtenerCitas(){
        return servicio.obtenerCitas();
    }
}
