/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author elias
 */
public class Atencion {
    
    // Representa la atención clínica resultante de una cita médica.
    
    private String codigo;
    private Cita cita;
    private String diagnostico;
    private String observaciones;
    private String indicaciones;

    public Atencion(String codigo, Cita cita, String diagnóstico, String observaciones, String indicaciones) {
        this.codigo = codigo;
        this.cita = cita;
        this.diagnostico = diagnóstico;
        this.observaciones = observaciones;
        this.indicaciones = indicaciones;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnóstico) {
        this.diagnostico = diagnóstico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public void setIndicaciones(String indicaciones) {
        this.indicaciones = indicaciones;
    }
}
