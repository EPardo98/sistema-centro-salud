/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.util.List;
import modelo.Atencion;
import modelo.Cita;
import repositorio.AtencionRepositorio;
import repositorio.CitaRepositorio;

/**
 *
 * @author elias
 */
public class AtencionService {
    private final AtencionRepositorio repositorio;
    private final CitaRepositorio citaRepositorio;
    
    public AtencionService(){
        repositorio = AtencionRepositorio.getInstancia();
        citaRepositorio = CitaRepositorio.getInstancia();
    }
    
    public Atencion registrarAtencion(String codigoCita, String diagnostico,
            String observaciones, String indicaciones){
        
        String codLimpio = limpiar(codigoCita);
        diagnostico = limpiar(diagnostico);
        observaciones = limpiar(observaciones);
        indicaciones = limpiar(indicaciones);
        
        Cita cita = citaRepositorio.buscarPorCodigo(codLimpio);
        if(cita == null){
            throw new IllegalArgumentException("Debe seleccionar una cita "
                    + "válida.");
        }
        
        if(!cita.estaProgramada()){
            throw new IllegalArgumentException("Solo se pueden atender citas "
                    + "en estado PROGRAMADA (estado actual "
                    + cita.getEstado() + ").");
        }
        if (repositorio.buscarPorCodigo(cita.getCodigo()) != null) {
            throw new IllegalArgumentException("Esta cita ya fue registrada.");
        }
        
        if(diagnostico.isBlank() || indicaciones.isBlank()){
            throw new IllegalArgumentException("El diagnóstico y "
                    + "las observaciones son obligatorias.");
        }
        
        Atencion atencion = RegistroFactory.crearAtencion(cita, diagnostico, 
                observaciones, indicaciones);
        cita.marcarAtendida();
        repositorio.guardar(atencion);

        return atencion;
    }
    
    public List<Atencion> obtenerAtenciones(){
        return repositorio.obtenerTodas();
    }
    
    public String limpiar(String texto){
        return texto == null ? "" : texto.trim();
    }
    
}
