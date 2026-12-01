/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import modelo.Cita;
import modelo.Doctor;
import modelo.Paciente;
import repositorio.CitaRepositorio;

/**
 *
 * @author elias
 */
public class CitaService {
    
    private final CitaRepositorio repositorio;
    
    public CitaService() {
        this.repositorio = CitaRepositorio.getInstancia();
    }
    
    public Cita programarCita(Paciente paciente, Doctor doctor, LocalDate fecha, 
            LocalTime hora, String motivo, String prioridad){
        
        String motivoLimpio = motivo == null ? "" : motivo.trim();
        
        if(paciente == null){
            throw new IllegalArgumentException("Debe seleccionar un paciente.");
        }
        if(doctor == null){
            throw new IllegalArgumentException("Debe seleccionar un doctor.");
        }
        if(fecha == null || hora == null){
            throw new IllegalArgumentException("Debe ingresar una fecha y "
                    + "hora válida.");
        }
        
        if(fecha.isBefore(LocalDate.now())){
            throw new IllegalArgumentException("No se puede programar una cita"
                    + " en una fecha pasada.");
        }
        if(motivoLimpio.isBlank()){
            throw new IllegalArgumentException("El motivo de la cita es "
                    + "obligatorio");
        }
        
        String prioridadLimpia = (prioridad == null || prioridad.isBlank()) 
                ? "Normal" : prioridad.trim();
        
        // cruces entre horarios en citas programadas
        for (Cita existente : repositorio.obtenerTodas()){
            if(existente.estaProgramada() && existente.getFecha().equals(fecha)
                    && existente.getHora().equals(hora)){
                if (existente.getDoctor().getCodigo().equals(doctor.getCodigo())){
                    throw new IllegalArgumentException("El doctor ya tiene "
                            + "una cita programada a esa hora.");
                }
                if (existente.getPaciente().getDni().equals(paciente.getDni())){
                    throw new IllegalArgumentException("El paciente ya tiene"
                            + " una cita a esa hora");
                }
            }
        }
        
        Cita nuevaCita = RegistroFactory.crearCita(paciente, doctor, fecha, 
                hora, motivoLimpio, prioridadLimpia);
        
        repositorio.guardar(nuevaCita);
        
        return nuevaCita;
    }
    
    public void cancelarCita(String codigoCita){
        Cita cita = repositorio.buscarPorCodigo(codigoCita == null ? "" : 
                codigoCita.trim());
        if (cita == null){
            throw new IllegalArgumentException("No se encontró la cita con "
                    + "código: " + codigoCita);
        }
        cita.cancelar();
    }
    
    public List<Cita> obtenerCitas(){
        return repositorio.obtenerTodas();
    }
    
}
