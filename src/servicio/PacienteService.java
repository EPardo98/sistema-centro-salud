/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.time.LocalDate;
import java.util.List;
import modelo.Paciente;
import repositorio.PacienteRepositorio;

/**
 *
 * @author elias
 */
public class PacienteService {

    private final PacienteRepositorio repositorio;
    
    public PacienteService () {
        this.repositorio = PacienteRepositorio.getInstancia();
    }
    
    public Paciente registrarPaciente (String dni, String nombres,
            String apellidos, LocalDate fechaNacimiento, String sexo,
            String telefono, String direccion, String seguro) {
        
        // Formatear datos de entrada
        dni = limpiar(dni);
        nombres = limpiar(nombres);
        apellidos = limpiar(apellidos);
        sexo = limpiar(sexo);
        telefono = limpiar(telefono);
        direccion = limpiar(direccion);
        seguro = limpiar(seguro);
        
        // Validacion
        validarDatos(dni, nombres, apellidos, fechaNacimiento, sexo, seguro);
        
        // verificar existencia de dni
        if (repositorio.buscarPorDni(dni) != null){
            throw new IllegalArgumentException(
                    "El DNI ya se encuentra registrado"
            );
        }
        
        // crear y almacenar el paciente
        Paciente paciente = RegistroFactory.crearPaciente(dni, nombres, 
                apellidos, fechaNacimiento, sexo, telefono, direccion, seguro);
        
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
            String seguro) {

        if (dni.isBlank() || nombres.isBlank() || apellidos.isBlank() 
                || sexo.isBlank() || seguro.isBlank()) {

            throw new IllegalArgumentException(
                    "Complete todos los campos obligatorios (*)"
            );
        }

        if (!dni.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "El DNI debe contener exáctamente ocho dígitos numéricos."
            );
        }

        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Ingrese una fecha de nacimiento válida"
            );
        }
    }
    
    private String limpiar(String texto){
        return texto == null ? "" : texto.trim();
    }
    
    public List<Paciente> obtenerPacientes() {
        return repositorio.obtenerTodos();
    }
}
