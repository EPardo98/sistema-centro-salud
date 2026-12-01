/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.util.List;
import modelo.Especialidad;
import repositorio.EspecialidadRepositorio;

public class EspecialidadService {

    private final EspecialidadRepositorio repositorio;

    public EspecialidadService() {
        this.repositorio = EspecialidadRepositorio.getInstancia();
    }
    
    public Especialidad registrarEspecialidad(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        
        if (limpio.isBlank()) {
            throw new IllegalArgumentException("El nombre de la especialidad es obligatorio.");
        }
        if (repositorio.buscarPorNombre(limpio) != null) {
            throw new IllegalArgumentException("La especialidad ya se encuentra registrada.");
        }
        
        Especialidad especialidad = RegistroFactory.crearEspecialidad(limpio);
        repositorio.guardar(especialidad);
        
        return especialidad;
    }

    public List<Especialidad> obtenerEspecialidades() {
        return repositorio.obtenerTodas();
    }
}
