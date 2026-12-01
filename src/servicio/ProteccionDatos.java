/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

/**
 *
 * @author elias
 * Permite enmascarar datos personales sensibles en tablas y reportes 
 * (ReporteService) para evitar su exposición en texto plano conforme
 * a la Ley N° 29733
 */

public class ProteccionDatos {
    
    private ProteccionDatos(){}; // no se puede instanciar
    
    public static String enmascararDni(String dni){
        if (dni == null || dni.length() < 4 ){
            return "****";
        }
        return "****" + dni.substring(dni.length() - 4);
    }
    
    public static String enmascararTelefono(String telefono){
        if (telefono == null || telefono.isBlank()){
            return "No registrado";
        }
        if (telefono.length() <= 4){
            return "****";
        }
        return "*".repeat(telefono.length() - 4) + telefono.substring(telefono.length() - 4);
    }
}
