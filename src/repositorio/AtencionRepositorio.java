/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repositorio;

import java.util.ArrayList;
import modelo.Atencion;

/**
 *
 * @author elias
 */
public class AtencionRepositorio {
    
    private static AtencionRepositorio instancia;
    
    private final ArrayList<Atencion> atenciones = new ArrayList<>();
    
    private AtencionRepositorio(){};
    
    public static AtencionRepositorio getInstancia(){
        if (instancia == null){
            instancia = new AtencionRepositorio();
        }
        
        return instancia;
    }
    
    public  void guardar(Atencion ate){
        atenciones.add(ate);
    }
    
    public Atencion buscarPorCodigo(String codigoCita){
        for (Atencion ate : atenciones){
            if (ate.getCita() != null && ate.getCita().getCodigo().equalsIgnoreCase(codigoCita)){
                return ate;
            }
        }
        
        return null;
    }
    
    public ArrayList<Atencion> obtenerTodas(){
        return new ArrayList<>(atenciones);
    }
    
}
