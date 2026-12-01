/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.util.List;
import modelo.Atencion;
import servicio.AtencionService;

/**
 *
 * @author elias
 */
public class AtencionController {
    private final AtencionService servicio;
    
    public AtencionController(){
        this.servicio = new AtencionService();
    }
    
    public Atencion registrarAtencion(String codigoCita, String diagnostico,
            String observaciones, String indicaciones){
        return servicio.registrarAtencion(codigoCita, diagnostico, 
                observaciones, indicaciones);
    }
    
    public List<Atencion> obtenerAtenciones(){
        return servicio.obtenerAtenciones();
    }
}
