/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.util.List;
import modelo.Doctor;
import modelo.Especialidad;
import repositorio.DoctorRepositorio;

/**
 *
 * @author elias
 */
public class DoctorService {
    
    private final DoctorRepositorio repositorio;

    public DoctorService() {
        this.repositorio = DoctorRepositorio.getInstancia();
    }
    
    public Doctor registrarDoctor(String dni, String nombres, String apellidos,
            String telefono, Especialidad especialidad){
        dni = limpiar(dni);
        nombres = limpiar(nombres);
        apellidos = limpiar(apellidos);
        telefono = limpiar(telefono);
        
        if (dni.isBlank() || nombres.isBlank() || apellidos.isBlank()){
            throw new IllegalArgumentException("DNI, nombres y apellidos del "
                    + "doctor son obligatorios");
        }
        
        if(!dni.matches("\\d{8}")){
            throw new IllegalArgumentException("El DNI del doctor debe tener "
                    + "8 dígitos numéricos.");
        }
        
        if (especialidad == null){
            throw new IllegalArgumentException("Debe seleccionar una "
                    + "especialidad para el doctor");
        }
        
        // duplicados
        if (repositorio.buscarPorDni(dni) != null){
            throw new IllegalArgumentException("Ya existe un doctor con ese DNI.");
        }
        
        // crear doctor
        Doctor doctor = RegistroFactory.crearDoctor(dni, nombres, apellidos, 
                telefono, especialidad);
        
        // almacenar doctor
        repositorio.guardar(doctor);
        
        return doctor;
    }
    
    public Doctor buscarPorDni(String dni){
        return repositorio.buscarPorDni(limpiar(dni));
    }
    
    public List<Doctor> obtenerDoctores(){
        return repositorio.obtenerTodos();
    }
    
    private String limpiar(String texto){
        return texto == null ? "" : texto.trim();
    }
    
}
