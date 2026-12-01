/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repositorio;

import java.util.ArrayList;
import modelo.Especialidad;
import servicio.RegistroFactory;

/**
 *
 * @author elias
 * Repositorio singleton en memoria para especialidades médicas
 */
public class EspecialidadRepositorio {
    private static EspecialidadRepositorio instancia;
    
    private final ArrayList<Especialidad> especialidades = new ArrayList<>();
    
    private EspecialidadRepositorio(){
        // Datos iniciales
        especialidades.add(RegistroFactory.crearEspecialidad("Medicina general"));
        especialidades.add(RegistroFactory.crearEspecialidad("Pediatría"));
        especialidades.add(RegistroFactory.crearEspecialidad("Obstetricia"));
        especialidades.add(RegistroFactory.crearEspecialidad("Enfermería"));
    };
    
    public static EspecialidadRepositorio getInstancia(){
        if (instancia == null){
            instancia = new EspecialidadRepositorio();
        }
        return instancia;
    }
    
    public void guardar(Especialidad especialidad){
        especialidades.add(especialidad);
    }
    
    public Especialidad buscarPorNombre(String nombre){
        for(Especialidad esp : especialidades){
            if (esp.getNombre().equalsIgnoreCase(nombre.trim())){
                return esp;
            }
        }
        return null;
    }
    
    public ArrayList<Especialidad> obtenerTodas(){
        return new ArrayList<>(especialidades);
    }
    
}
