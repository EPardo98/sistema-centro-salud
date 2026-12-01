/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.time.LocalDate;
import java.util.ArrayList;
import modelo.Paciente;
import repositorio.PacienteRepositorio;

/**
 *
 * @author elias
 */
public class PacienteService {

    private PacienteRepositorio repositorio;
    
    public PacienteService () {
        repositorio = new PacienteRepositorio();
    }
    
    public Paciente registrarPaciente (String dni, 
            String nombres, 
            String apellidos,
            LocalDate fechaNacimiento,
            String sexo,
            String telefono,
            String direccion,
            String seguro) {
        
        // Formatear datos de entrada
        dni = limpiar(dni);
        nombres = limpiar(nombres);
        apellidos = limpiar(apellidos);
        sexo = limpiar(sexo);
        telefono = limpiar(telefono);
        direccion = limpiar(direccion);
        seguro = limpiar(seguro);
        
        // Validacion
        validarDatos(dni, nombres, apellidos, fechaNacimiento, sexo, 
                direccion, seguro
        );
        
        // verificar existencia de dni
        if (repositorio.buscarPorDni(dni) != null){
            throw new IllegalArgumentException(
                    "El DNI ya se encuentra registrado"
            );
        }
        
        // crear y almacenar el paciente
        Paciente paciente = new Paciente (
                dni,
                nombres,
                apellidos,
                fechaNacimiento,
                sexo,
                telefono,
                direccion,
                seguro
        );
        
        repositorio.guardar(paciente);
        
        return paciente;
    }
    
    public Paciente buscarPorDNI(String dni){
        dni = limpiar(dni);
        
        if(!dni.matches("\\d{8}")){
            throw new IllegalArgumentException (
                    "El DNI debe tener ocho dígitos"
            );
        }
        return repositorio.buscarPorDni(dni);
    }
    
    private void validarDatos(
            String dni,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            String sexo,
            String direccion,
            String seguro) {

        if (dni.isBlank() || nombres.isBlank()
                || apellidos.isBlank() || sexo.isBlank()
                || direccion.isBlank() || seguro.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos los campos obligatorios deben completarse."
            );
        }

        if (!dni.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "El DNI debe tener ocho dígitos."
            );
        }

        if (fechaNacimiento == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar la fecha de nacimiento."
            );
        }

        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de nacimiento no puede ser futura."
            );
        }
    }
    
    private String limpiar(String texto){
        return texto == null ? "" : texto.trim();
    }
    
    public ArrayList<Paciente> obtenerPacientes() {
        return repositorio.obtenerTodos();
    }
}
