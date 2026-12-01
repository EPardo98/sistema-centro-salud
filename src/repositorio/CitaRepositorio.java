/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repositorio;

import java.util.ArrayList;
import modelo.Cita;

/**
 *
 * @author elias
 */
public class CitaRepositorio {
    
    private static CitaRepositorio instancia;
    private final ArrayList<Cita> citas = new ArrayList<>();
    
    private CitaRepositorio(){};
    
    public static CitaRepositorio getInstancia(){
        if (instancia == null){
            instancia = new CitaRepositorio();
        }
        
        return instancia;
    }
    
    public void guardar(Cita cit){
        citas.add(cit);
    }
    
    public Cita buscarPorCodigo(String codigo){
        for (Cita cit : citas){
            if (cit.getCodigo().equalsIgnoreCase(codigo)){
                return cit;
            }
        }
        
        return null;
    }
    
    public ArrayList<Cita> obtenerTodas(){
        return new ArrayList<>(citas);
    }
    
}
