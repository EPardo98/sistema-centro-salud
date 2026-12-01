/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import modelo.Atencion;
import modelo.Cita;
import modelo.Paciente;
import repositorio.AtencionRepositorio;
import repositorio.CitaRepositorio;
import repositorio.PacienteRepositorio;

/**
 * Servicio de consultas y reportes mediante funciones de orden superior 
 * (filter, map, reduce, groupingBy).
 */
public class ReporteService {

    private final PacienteRepositorio pacienteRepo;
    private final CitaRepositorio citaRepo;
    private final AtencionRepositorio atencionRepo;

    public ReporteService() {
        this.pacienteRepo = PacienteRepositorio.getInstancia();
        this.citaRepo = CitaRepositorio.getInstancia();
        this.atencionRepo = AtencionRepositorio.getInstancia();
    }

    /**
     * Función de orden superior: filter()
     * Busca pacientes cuyo código, DNI o nombre coincida con el texto ingresado.
     */
    public List<Paciente> buscarPacientes(String filtro) {
        String criterio = filtro == null ? "" : filtro.trim().toLowerCase();
        if (criterio.isEmpty()) {
            return pacienteRepo.obtenerTodos();
        }
        return pacienteRepo.obtenerTodos().stream()
                .filter(p -> p.getCodigo().toLowerCase().contains(criterio)
                        || p.getDni().contains(criterio)
                        || p.getNombreCompleto().toLowerCase().contains(criterio))
                .collect(Collectors.toList());
    }

    /**
     * Función de orden superior: filter()
     * Filtra las citas registradas según su estado (PROGRAMADA, ATENDIDA, CANCELADA o TODAS).
     */
    public List<Cita> filtrarCitasPorEstado(String estado) {
        if (estado == null || estado.isBlank() || "TODAS".equalsIgnoreCase(estado)) {
            return citaRepo.obtenerTodas();
        }
        return citaRepo.obtenerTodas().stream()
                .filter(c -> c.getEstado().equalsIgnoreCase(estado.trim()))
                .collect(Collectors.toList());
    }

    /**
     * Función de orden superior: map() + Ley N.° 29733
     * Transforma la lista de pacientes en filas con DNI y teléfono enmascarados.
     */
    public List<Object[]> obtenerFilasPacientesProtegidas(String filtro) {
        return buscarPacientes(filtro).stream()
                .map(p -> new Object[]{
                    p.getCodigo(),
                    ProteccionDatos.enmascararDni(p.getDni()),
                    p.getNombres(),
                    p.getApellidos(),
                    p.getEdad(),
                    p.getSexo(),
                    ProteccionDatos.enmascararTelefono(p.getTelefono()),
                    p.getSeguro()
                })
                .collect(Collectors.toList());
    }

    /**
     * Funciones de orden superior: map() + reduce()
     * Calcula la suma total de edades para obtener el promedio de edad de pacientes atendibles.
     */
    public double calcularEdadPromedioPacientes() {
        List<Paciente> pacientes = pacienteRepo.obtenerTodos();
        if (pacientes.isEmpty()) {
            return 0.0;
        }
        int sumaEdades = pacientes.stream()
                .map(Paciente::getEdad)
                .reduce(0, Integer::sum);
        return sumaEdades * 1.0 / pacientes.size();
    }
    
    /**
     * Agrupación funcional: cuenta cuántas atenciones se realizaron por especialidad.
     */
    public Map<String, Long> contarAtencionesPorEspecialidad() {
        return atencionRepo.obtenerTodas().stream()
                .collect(Collectors.groupingBy(
                        a -> a.getCita().getDoctor().getEspecialidad().getNombre(),
                        Collectors.counting()
                ));
    }

    /**
     * Agrupación funcional: cuenta cuántas citas tiene asignadas cada doctor.
     */
    public Map<String, Long> contarCitasPorDoctor() {
        return citaRepo.obtenerTodas().stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDoctor().obtenerResumen(),
                        Collectors.counting()
                ));
    }
    
    public List<Cita> filtrarCitas(LocalDate fecha, String estado) {
    return citaRepo.obtenerTodas().stream()
            .filter(c -> fecha == null || c.getFecha().equals(fecha))
            .filter(c -> estado == null || estado.isBlank()
                    || "Todos".equalsIgnoreCase(estado)
                    || "TODAS".equalsIgnoreCase(estado)
                    || c.getEstado().equalsIgnoreCase(estado.trim()))
            .sorted(Comparator.comparing(Cita::getFecha).thenComparing(Cita::getHora))
            .collect(Collectors.toList());
}
    
    public List<Atencion> obtenerAtenciones() {
        return atencionRepo.obtenerTodas();
    }
}
