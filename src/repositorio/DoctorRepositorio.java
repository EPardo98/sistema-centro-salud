/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repositorio;

import java.util.ArrayList;
import modelo.Doctor;
import modelo.Especialidad;
import servicio.RegistroFactory;

/**
 *
 * @author elias
 * Repositorio Singleton en memoria para el personal médico
 */
public class DoctorRepositorio {
    private static DoctorRepositorio instancia;
    
    private final ArrayList<Doctor> doctores = new ArrayList<>();
    
    private DoctorRepositorio(){
        // Datos iniciales de las especialidades básicas
        EspecialidadRepositorio espRepo = EspecialidadRepositorio.getInstancia();
        Especialidad medGeneral1 = espRepo.buscarPorNombre("Medicina general");
        Especialidad medGeneral2 = espRepo.buscarPorNombre("Medicina general");
        Especialidad pediatria = espRepo.buscarPorNombre("Pediatría");
        Especialidad enfermeria = espRepo.buscarPorNombre("Enfermería");
        Especialidad obstetricia = espRepo.buscarPorNombre("Obstetricia");
        
        if (medGeneral1 != null){
            doctores.add(RegistroFactory.crearDoctor("40112233", "Elena", "Rojas Vargas", "976000111", medGeneral1));
        }
        if (medGeneral1 != null){
            doctores.add(RegistroFactory.crearDoctor("41154874", "Roberto", "Cardenas Rojdas", "993859881", medGeneral2));
        }
        if (pediatria != null){
            doctores.add(RegistroFactory.crearDoctor("41223344", "Marco", "Quispe Huamán", "976000222", pediatria));
        }
        
        if (enfermeria != null){
            doctores.add(RegistroFactory.crearDoctor("09752231", "Leonarda", "Llamocca", "976000222", enfermeria));
        }
        if (obstetricia != null){
            doctores.add(RegistroFactory.crearDoctor("77166940", "Tania", "Huamani Quispe", "915059730", obstetricia));
        }
    }
    
    public static DoctorRepositorio getInstancia(){
        if (instancia == null){
            instancia = new DoctorRepositorio();
        }
        
        return instancia;
    }
    
    public void guardar(Doctor doc){
        doctores.add(doc);
    }
    
    public Doctor buscarPorDni(String dni){
        for (Doctor doc : doctores){
            if (doc.getDni().equals(dni)){
                return doc;
            }
        }
        
        return null;
    }
    
    public ArrayList<Doctor> obtenerTodos(){
        return new ArrayList<>(doctores);
    }
}
