package servicio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import modelo.Atencion;
import modelo.Cita;
import modelo.Doctor;
import modelo.Paciente;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias automatizadas del sistema SIGES - Rural.
 */
public class SistemaSaludTest {

    /**
     * Prueba 1: Verifica el registro válido de un paciente con código Factory
     * y que el sistema rechace un DNI duplicado.
     */
    @Test
    public void debeRegistrarPacienteYRechazarDniDuplicado() {
        // Arrange
        PacienteService pacienteService = new PacienteService();

        // Act
        Paciente registrado = pacienteService.registrarPaciente(
                "81000001", "Lucía", "Huamán Rojas",
                LocalDate.of(1998, 5, 10), "Femenino",
                "976810001", "Chugur", "SIS"
        );

        // Assert (registro válido)
        assertNotNull(registrado);
        assertTrue(registrado.getCodigo().startsWith("PAC-"));
        assertTrue(registrado.getEdad() >= 25);

        // Assert (rechazo de DNI duplicado)
        try {
            pacienteService.registrarPaciente(
                    "81000001", "Otro", "Usuario",
                    LocalDate.of(1990, 1, 1), "Masculino",
                    "976000000", "Chugur", "EsSalud"
            );
            fail("Debió lanzar IllegalArgumentException por DNI duplicado.");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().toLowerCase().contains("dni"));
        }
    }

    /**
     * Prueba 2: Verifica que no se permitan dos citas en la misma fecha y hora
     * para el mismo profesional médico.
     */
    @Test
    public void debeImpedirCruceDeHorarioDelMismoDoctor() {
        // Arrange
        PacienteService pacienteService = new PacienteService();
        DoctorService doctorService = new DoctorService();
        CitaService citaService = new CitaService();

        Paciente p1 = pacienteService.registrarPaciente(
                "82000001", "Mario", "Salazar Vega",
                LocalDate.of(1987, 3, 20), "Masculino",
                "976820001", "Chugur", "SIS"
        );
        Paciente p2 = pacienteService.registrarPaciente(
                "82000002", "Carmen", "Díaz Soto",
                LocalDate.of(1995, 9, 14), "Femenino",
                "976820002", "Chugur", "SIS"
        );
        Doctor doctor = doctorService.obtenerDoctores().get(0);
        LocalDate fechaFutura = LocalDate.now().plusDays(5);
        LocalTime MismaHora = LocalTime.of(14, 0);

        // Act (primera cita válida)
        Cita primera = citaService.programarCita(
                p1, doctor, fechaFutura, MismaHora, "Chequeo general", "Media"
        );
        assertNotNull(primera);

        // Assert (segunda cita en el mismo horario debe fallar)
        try {
            citaService.programarCita(
                    p2, doctor, fechaFutura, MismaHora, "Dolor de cabeza", "Alta"
            );
            fail("Debió rechazar el cruce de horario del mismo doctor.");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().toLowerCase().contains("cita"));
        }
    }

    /**
     * Prueba 3: Verifica que registrar una atención marque la cita como ATENDIDA
     * e impida cancelarla posteriormente.
     */
    @Test
    public void debeRegistrarAtencionYActualizarEstadoDeCita() {
        // Arrange
        PacienteService pacienteService = new PacienteService();
        DoctorService doctorService = new DoctorService();
        CitaService citaService = new CitaService();
        AtencionService atencionService = new AtencionService();

        Paciente paciente = pacienteService.registrarPaciente(
                "83000001", "Jorge", "Castillo Paz",
                LocalDate.of(1975, 11, 2), "Masculino",
                "976830001", "Chugur", "SIS"
        );
        Doctor doctor = doctorService.obtenerDoctores().get(0);
        Cita cita = citaService.programarCita(
                paciente, doctor, LocalDate.now().plusDays(6),
                LocalTime.of(15, 30), "Control arterial", "Alta"
        );

        // Act
        Atencion atencion = atencionService.registrarAtencion(
                cita.getCodigo(),
                "I10 - Hipertensión arterial",
                "Paciente estable",
                "Enalapril 10 mg cada 12 horas"
        );

        // Assert
        assertNotNull(atencion);
        assertEquals(Cita.ESTADO_ATENDIDA, cita.getEstado());

        // Una cita ya atendida no debe poder cancelarse
        try {
            citaService.cancelarCita(cita.getCodigo());
            fail("No se debe poder cancelar una cita ya atendida.");
        } catch (IllegalStateException ex) {
            assertTrue(ex.getMessage().toLowerCase().contains("atendida"));
        }
    }

    /**
     * Prueba 4: Verifica el cumplimiento de la Ley N.° 29733 asegurando que
     * DNI y teléfono se enmascaren en las salidas de consulta.
     */
    @Test
    public void debeEnmascararDatosSensiblesEnConsultas() {
        // Arrange
        PacienteService pacienteService = new PacienteService();
        ReporteService reporteService = new ReporteService();

        pacienteService.registrarPaciente(
                "84009876", "Elena", "Mendoza Ríos",
                LocalDate.of(2000, 6, 18), "Femenino",
                "987651234", "Chugur", "EsSalud"
        );

        // Act (usa filter + map internos de ReporteService)
        List<Object[]> filas = reporteService.obtenerFilasPacientesProtegidas("84009876");

        // Assert
        assertEquals(1, filas.size());
        String dniMostrado = filas.get(0)[1].toString();
        String telMostrado = filas.get(0)[6].toString();

        assertEquals("****9876", dniMostrado);
        assertEquals("*****1234", telMostrado);
        assertNotEquals("84009876", dniMostrado);
    }

    /**
     * Prueba 5: Verifica las operaciones funcionales (filter y groupingBy)
     * en ReporteService sobre citas y atenciones.
     */
    @Test
    public void debeGenerarConteosFuncionalesEnReportes() {
        // Arrange
        PacienteService pacienteService = new PacienteService();
        DoctorService doctorService = new DoctorService();
        CitaService citaService = new CitaService();
        AtencionService atencionService = new AtencionService();
        ReporteService reporteService = new ReporteService();

        Doctor doctor = doctorService.obtenerDoctores().get(1); // Pediatría
        String nombreEsp = doctor.getEspecialidad().getNombre();
        long conteoInicial = reporteService.contarAtencionesPorEspecialidad()
                .getOrDefault(nombreEsp, 0L);

        Paciente paciente = pacienteService.registrarPaciente(
                "85000001", "Mateo", "Vargas Luna",
                LocalDate.of(2018, 2, 12), "Masculino",
                "976850001", "Chugur", "SIS"
        );
        Cita cita = citaService.programarCita(
                paciente, doctor, LocalDate.now().plusDays(7),
                LocalTime.of(16, 30), "Control pediátrico", "Normal"
        );

        // Act
        atencionService.registrarAtencion(
                cita.getCodigo(),
                "Z00.1 - Control de salud infantil",
                "Peso y talla adecuados",
                "Suplementación preventiva"
        );
        Map<String, Long> conteoFinal = reporteService.contarAtencionesPorEspecialidad();

        // Assert
        assertEquals(Long.valueOf(conteoInicial + 1), conteoFinal.get(nombreEsp));
        assertTrue(reporteService.calcularEdadPromedioPacientes() > 0);
    }
}