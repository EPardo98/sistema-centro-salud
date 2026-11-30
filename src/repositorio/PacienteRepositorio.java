/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repositorio;

import java.awt.List;
import java.util.ArrayList;
import modelo.Paciente;

/**
 *
 * @author elias
 */
public class PacienteRepositorio {
    
    private ArrayList<Paciente> pacientes = new ArrayList<>();
    
    // Guardar paciente en coleccion de objetos
    public void guardar(Paciente paciente) {
        pacientes.add(paciente);
    }
    
    // Buscar paciente por DNI
    public Paciente buscarPorDni (String dni) {
        for (Paciente paciente: pacientes) {
            if (paciente.getDni().equals(dni)) {
                return paciente;
            }
        }
        return null;
    }
    
    // Obtener todos los pacientes
    public ArrayList<Paciente> obtenerTodos() {
        return new ArrayList<>(pacientes);
    }
}
