/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import modelo.Cita;
import modelo.Paciente;
import servicio.ReporteService;

/**
 *
 * @author elias
 */
public class ReporteController {
    private final ReporteService servicio;
    
    public ReporteController(){
        this.servicio = new ReporteService();
    }
    
    public List<Paciente> buscarPacientes(String filtro) {
        return servicio.buscarPacientes(filtro);
    }

    public List<Object[]> obtenerFilasPacientesProtegidas(String filtro) {
        return servicio.obtenerFilasPacientesProtegidas(filtro);
    }

    public List<Cita> filtrarCitasPorEstado(String estado) {
        return servicio.filtrarCitasPorEstado(estado);
    }

    public double calcularEdadPromedioPacientes() {
        return servicio.calcularEdadPromedioPacientes();
    }

    public Map<String, Long> contarAtencionesPorEspecialidad() {
        return servicio.contarAtencionesPorEspecialidad();
    }

    public Map<String, Long> contarCitasPorDoctor() {
        return servicio.contarCitasPorDoctor();
    }
    
    public List<Cita> filtrarCitas(LocalDate fecha, String estado){
        return servicio.filtrarCitas(fecha, estado);
    }
    
}
