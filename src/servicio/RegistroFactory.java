package servicio;


import java.time.LocalDate;
import java.time.LocalTime;
import modelo.Atencion;
import modelo.Cita;
import modelo.Doctor;
import modelo.Especialidad;
import modelo.Paciente;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author elias
 * Patrón factory para centralizar la creación de entidades del sistema
 * con codigos correlativos automáticos y estados iniciales válidos
 */
public class RegistroFactory {
    private static int contadorPaciente = 1;
    private static int contadorDoctor = 1;
    private static int contadorCita = 1;
    private static int contadorAtencion = 1;
    private static int contadorEspecialidad = 1;
    
    private RegistroFactory(){};
    
    //Crear paciente
    public static Paciente crearPaciente(String dni, String nombres, 
            String apellidos, LocalDate fechaNacimiento, String sexo,
            String telefono, String direccion, String seguro) {
        
        String codigo = String.format("PAC-%03d", contadorPaciente++);
        
        return new Paciente(codigo, fechaNacimiento, sexo, direccion, seguro,
                dni, nombres, apellidos, telefono);
    }
    
    // Crear especialidad
    public static Especialidad crearEspecialidad (String nombre){
        return new Especialidad(contadorEspecialidad++, nombre);
    }
    
    // Crear doctor
    public static Doctor crearDoctor(String dni, String nombres, 
            String apellidos, String telefono, Especialidad especialidad){
        
        String codigo = String.format("DOC-%03d", contadorDoctor++);
        
        return new Doctor(codigo, especialidad, dni, nombres, apellidos, 
                telefono);
    }
    
    // Crear cita
    public static Cita crearCita(Paciente paciente, Doctor doctor, 
            LocalDate fecha, LocalTime hora, String motivo, String prioridad){
        
        String codigo = String.format("CIT-%03d", contadorCita++);
        
        return new Cita(codigo, paciente, doctor, fecha, hora, motivo, 
                prioridad, Cita.ESTADO_PROGRAMADA);
    }
    
    // Crear atencion
    public static Atencion crearAtencion(Cita cita, String diagnostico,
            String observaciones, String indicaciones){
        
        String codigo = String.format("ATE-%03d", contadorAtencion++);
        
        return new Atencion(codigo, cita, diagnostico, observaciones, 
                indicaciones);
    }
}
