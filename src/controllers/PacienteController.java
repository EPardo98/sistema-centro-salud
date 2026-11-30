/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package controllers;

import java.time.LocalDate;
import modelo.Paciente;
import java.util.ArrayList;
import servicio.PacienteService;

public class PacienteController {
    private PacienteService servicio;
    
    public PacienteController(){
        servicio = new PacienteService();
    }
 
    public Paciente registrarPaciente(
            String dni,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            String sexo,
            String telefono,
            String direccion,
            String seguro) {

        return servicio.registrarPaciente(
                dni,
                nombres,
                apellidos,
                fechaNacimiento,
                sexo,
                telefono,
                direccion,
                seguro
        );
    }

    public Paciente buscarPorDni(String dni) {
        return servicio.buscarPorDNI(dni);
    }

    public ArrayList<Paciente> obtenerPacientes() {
        return servicio.obtenerPacientes();
    }
}

