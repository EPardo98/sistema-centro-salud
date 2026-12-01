/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;
import java.time.Period;

/**
 *
 * @author elias
 */
public class Paciente extends Persona{

    private String codigo;
    private LocalDate fechaNacimiento;
    private String sexo;
    private String direccion;
    private String seguro;

    public Paciente(String codigo, LocalDate fechaNacimiento, String sexo, String direccion, String seguro, String dni, String nombres, String apellidos, String telefono) {
        super(dni, nombres, apellidos, telefono);
        this.codigo = codigo;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.direccion = direccion;
        this.seguro = seguro;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getSeguro() {
        return seguro;
    }

    public void setSeguro(String seguro) {
        this.seguro = seguro;
    }
    
    public int getEdad(){
        if (fechaNacimiento == null) {
            return 0;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }    
    
    @Override
    public String obtenerResumen() {
        return codigo + " - " + getNombreCompleto() + " | Seguro: " + seguro;
    }
    
    // para que JComboBox solo use codigo y nombre
    @Override
    public String toString(){
        return codigo + " - " + getNombreCompleto();
    }
}
