/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author elias
 */
public class Cita {
    
    // Citas médicas que vinculan un paciente con un doctor a cierta fecha y hora
    
    // Estados:
    public static final String ESTADO_PROGRAMADA = "PROGRAMADA";
    public static final String ESTADO_ATENDIDA = "ATENDIDA";
    public static final String ESTADO_CANCELADA = "CANCELADA";
    
    private String codigo;
    private Paciente paciente;
    private Doctor doctor;
    private LocalDate fecha;
    private LocalTime hora;
    private String motivo;
    private String prioridad;
    private String estado;

    public Cita(String codigo, Paciente paciente, Doctor doctor, LocalDate 
            fecha, LocalTime hora, String motivo, String prioridad, 
            String estado) {
        this.codigo = codigo;
        this.paciente = paciente;
        this.doctor = doctor;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.prioridad = prioridad;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }
    
    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public void cancelar(){
        if (ESTADO_ATENDIDA.equals(this.estado)){
            throw new IllegalStateException("No se puede cancelar una cita que ya fue atendida.");
        }
        this.estado = ESTADO_CANCELADA;
    }
    
    public void marcarAtendida(){
        if (ESTADO_CANCELADA.equals(this.estado)){
            throw new IllegalStateException("No se puede atender una cita que ya fue cancelada.");
        }
        this.estado = ESTADO_ATENDIDA;
    }
    
    public boolean estaProgramada(){
        return ESTADO_PROGRAMADA.equals(this.estado);
    }
    
    @Override
    public String toString(){
        return codigo + " | " + fecha + " " + hora + " | " + paciente.getNombreCompleto();
    }
}
