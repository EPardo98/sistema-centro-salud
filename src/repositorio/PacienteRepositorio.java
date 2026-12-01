/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repositorio;

import java.util.ArrayList;
import modelo.Paciente;

/**
 *
 * @author elias
 * Repositorio Singleton en memoria para almacenar y consultar pacientes
 */
public class PacienteRepositorio {
    
    private static PacienteRepositorio instancia; // declaración de la única instancia
    
    private final ArrayList<Paciente> pacientes = new ArrayList<>();
    
    private PacienteRepositorio(){};
    
    public static PacienteRepositorio getInstancia(){
        if(instancia == null){
            instancia = new PacienteRepositorio(); // creación de la única instancia
        }
        
        return instancia;
    }
    
    public void guardar(Paciente paciente){
        pacientes.add(paciente);
    }
    
    public Paciente buscarPorDni(String dni){
        for (Paciente paciente : pacientes){
            if (paciente.getDni().equals(dni)){
                return paciente;
            }
        }
        return null;
    }
    
    public ArrayList<Paciente> obtenerTodos(){
        return new ArrayList<>(pacientes);
    }
    
}
