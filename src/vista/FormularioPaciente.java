/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import controllers.PacienteController;
import controllers.ReporteController;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import modelo.Paciente;
import controllers.CitaController;
import controllers.DoctorController;
import java.awt.Color;
import java.awt.Component;
import java.time.LocalTime;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import modelo.Cita;
import modelo.Doctor;
import servicio.ProteccionDatos;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import controllers.AtencionController;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import modelo.Atencion;
import controllers.EspecialidadController;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.Map;
import modelo.Especialidad;

public class FormularioPaciente extends JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(FormularioPaciente.class.getName());
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PacienteController pacienteController;
    private final ReporteController reporteController;
    private DefaultTableModel modeloTablaPacientes;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private final DoctorController doctorController;
    private final CitaController citaController;
    private DefaultTableModel modeloTablaCitas;
    private final AtencionController atencionController;
    private DefaultTableModel modeloTablaAtenciones;
    private List<Atencion> atencionesMostradas = new ArrayList<>();
    private JTextField txtAtencionDesde;
    private JTextField txtAtencionHasta;
    private JComboBox<Object> cboAtencionPaciente;
    private JLabel lblConteoAtenciones;
    private JTable tblAtenciones;
    private JTextArea txtDetalleAtencion;
    private final EspecialidadController especialidadController;
    private JLabel lblKpiPacientesValor;
    private JLabel lblKpiPacientesSub;
    private JLabel lblKpiProgramadasValor;
    private JLabel lblKpiProgramadasSub;
    private JLabel lblKpiAtendidasValor;
    private JLabel lblKpiCanceladasValor;
    private DefaultTableModel modeloReporteEspecialidades;
    private DefaultTableModel modeloReporteDoctores;
    private JTextArea txtResumenConsolidado;
    
    public FormularioPaciente() {
        initComponents();
        configurarLayoutResponsivo();
        setMinimumSize(new Dimension(1020, 650));
        setTitle("SIGES - Rural | Centro de Salud Santa Rosa");
        setLocationRelativeTo(null);

        this.pacienteController = new PacienteController();
        this.reporteController = new ReporteController();
        this.doctorController = new DoctorController();
        this.citaController = new CitaController();
        this.atencionController = new AtencionController();
        this.especialidadController = new EspecialidadController();

        cargarCasosBase();

        configurarTablaPacientes();
        configurarEventosPacientes();
        actualizarTablaPacientes();
        configurarPestanaCitas();
        configurarPestanaAtenciones();
        configurarPestanaReportes();
    }
    
        private void cargarCasosBase() {
        if (!pacienteController.obtenerPacientes().isEmpty()) {
            return;
        }

        // Casos ficticios
        Paciente p1 = pacienteController.registrarPaciente(
                "71008901", "Rosa", "Quispe Cabanillas",
                LocalDate.of(1992, 4, 15), "Femenino",
                "976111901", "Caserío Coyunde, Chugur", "SIS"
        );
        Paciente p2 = pacienteController.registrarPaciente(
                "72008902", "Juan", "Pérez Díaz",
                LocalDate.of(1985, 8, 22), "Masculino",
                "976222902", "Jr. Comercio 140, Chugur", "SIS"
        );
        Paciente p3 = pacienteController.registrarPaciente(
                "73008903", "María", "Chávez Rojas",
                LocalDate.of(2001, 11, 3), "Femenino",
                "976333903", "Centro Poblado Perlamayo", "EsSalud"
        );
        Paciente p4 = pacienteController.registrarPaciente(
                "74008904", "Pedro", "Sánchez Llanos",
                LocalDate.of(1964, 2, 10), "Masculino",
                "976444904", "Caserío El Tingo, Chugur", "SIS"
        );
        Paciente p5 = pacienteController.registrarPaciente(
                "75008905", "Ana", "Torres Vásquez",
                LocalDate.of(2016, 7, 19), "Femenino",
                "976555905", "Barrio Santa Rosa, Chugur", "SIS"
        );

        // 2. Obtener doctores precargados
        List<Doctor> doctores = doctorController.obtenerDoctores();
        if (doctores.isEmpty()) {
            return;
        }
        Doctor docGeneral = doctores.get(0);
        Doctor docPediatria = doctores.size() > 1 ? doctores.get(1) : docGeneral;
        Doctor docEnfermeria = doctores.size() > 2 ? doctores.get(2) : docGeneral;

        LocalDate hoy = LocalDate.now();

        
        Cita c1 = citaController.programarCita(
                p1, docGeneral, hoy, LocalTime.of(8, 30),
                "Control de presión arterial", "Alta"
        );
        atencionController.registrarAtencion(
                c1.getCodigo(),
                "I10 - Hipertensión esencial primaria",
                "PA: 145/90 mmHg, paciente orientada y estable.",
                "Losartán 50 mg cada 24 horas por 30 días y dieta baja en sal."
        );

        citaController.programarCita(
                p5, docPediatria, hoy, LocalTime.of(10, 0),
                "Control de crecimiento y desarrollo (CRED)", "Media"
        );
        Cita c3 = citaController.programarCita(
                p2, docGeneral, hoy, LocalTime.of(11, 0),
                "Dolor abdominal agudo", "Alta"
        );
        citaController.cancelarCita(c3.getCodigo());

        Cita c4 = citaController.programarCita(
                p3, docEnfermeria, hoy.plusDays(1), LocalTime.of(9, 30),
                "Consejería de salud preventiva", "Baja"
        );
        citaController.cancelarCita(c4.getCodigo());
    }
    
    private void configurarTablaPacientes() {
        modeloTablaPacientes = new DefaultTableModel(
                new Object[]{"Código", "DNI", "Nombres", "Apellidos", "Edad", "Sexo", "Teléfono", "Seguro"}, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblPacientes.setModel(modeloTablaPacientes);
    }

    private void configurarEventosPacientes() {
        // Evento clic en botón "Guardar paciente"
        jButton1.addActionListener(e -> guardarPaciente());

        // Evento clic en botón "Limpiar"
        jButton2.addActionListener(e -> limpiarFormularioPaciente());

        // Evento de escritura en tiempo real en campo "Buscar"
        txtBuscarPacientes.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarTablaPacientes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarTablaPacientes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarTablaPacientes();
            }
        });
    }

    private void actualizarTablaPacientes() {
        modeloTablaPacientes.setRowCount(0);
        String filtro = txtBuscarPacientes.getText();
        List<Object[]> filas = reporteController.obtenerFilasPacientesProtegidas(filtro);
        for (Object[] fila : filas) {
            modeloTablaPacientes.addRow(fila);
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        txtDni = new javax.swing.JTextField();
        txtNombres = new javax.swing.JTextField();
        textApellidos = new javax.swing.JTextField();
        txtNacimiento = new javax.swing.JTextField();
        cboSexo = new javax.swing.JComboBox<>();
        txtTelefono = new javax.swing.JTextField();
        txtDireccion = new javax.swing.JTextField();
        cboSeguro = new javax.swing.JComboBox<>();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPacientes = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        txtBuscarPacientes = new javax.swing.JTextField();
        jPanel8 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        cboCitaPaciente = new javax.swing.JComboBox<>();
        cboCitaDoctor = new javax.swing.JComboBox<>();
        txtCitaHora = new javax.swing.JTextField();
        txtCitaMotivo = new javax.swing.JTextField();
        cboCitaPrioridad = new javax.swing.JComboBox<>();
        txtCitaFecha = new javax.swing.JTextField();
        btnProgramarCita = new javax.swing.JButton();
        btnAtenderCita = new javax.swing.JButton();
        btnCancelarCita = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        txtFiltroFechaCita = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        cboFiltroEstadoCita = new javax.swing.JComboBox<>();
        lblConteoCitas = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCitas = new javax.swing.JTable();
        lblDetalleCita = new javax.swing.JLabel();
        btnHoyCita = new javax.swing.JButton();
        btnRefrescarCitas = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jTabbedPane1.setBackground(new java.awt.Color(204, 204, 204));
        jTabbedPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setText("DNI*");

        jLabel5.setText("Nombres*");

        jLabel6.setText("Apellidos*");

        jLabel7.setText("Nacimiento (dd/MM/yyyy)");

        jLabel8.setText("Sexo*");

        jLabel9.setText("Teléfono");

        jLabel10.setText("Dirección");

        jLabel11.setText("Seguro*");

        jLabel12.setText("Datos del paciente");

        jLabel13.setForeground(new java.awt.Color(153, 153, 153));
        jLabel13.setText("Los campos con * son obligatorios");

        jButton1.setBackground(new java.awt.Color(29, 152, 149));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Guardar paciente");

        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setText("Limpiar");

        txtNombres.addActionListener(this::txtNombresActionPerformed);

        cboSexo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Femenino", "Masculino" }));

        cboSeguro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SIS", "EsSalud", "Privado", "Sin seguro" }));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addGap(71, 71, 71)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(54, 54, 54))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel13))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel5)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel8)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel11))
                                .addGap(23, 23, 23)
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtDni)
                                    .addComponent(txtNombres)
                                    .addComponent(textApellidos)
                                    .addComponent(txtNacimiento)
                                    .addComponent(cboSexo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtTelefono)
                                    .addComponent(txtDireccion)
                                    .addComponent(cboSeguro, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))))
                .addGap(18, 18, 18))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtDni, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtNombres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(textApellidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtNacimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(cboSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(cboSeguro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addContainerGap(48, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        tblPacientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblPacientes);

        jLabel3.setText("Buscar:");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 586, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscarPacientes, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtBuscarPacientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Pacientes");

        jLabel2.setForeground(new java.awt.Color(153, 153, 153));
        jLabel2.setText("Registro y busqueda de pacientes del centro de salud");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jTabbedPane1.addTab("Pacientes", jPanel1);

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel16.setText("Citas médicas");

        jLabel17.setForeground(new java.awt.Color(153, 153, 153));
        jLabel17.setText("Programación y seguimientos de citas de 30 minutos");

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));

        jLabel18.setText("Nueva cita");

        jLabel19.setForeground(new java.awt.Color(153, 153, 153));
        jLabel19.setText("Duración: 30 min");

        jLabel20.setText("Paciente *");

        jLabel21.setText("Profesional *");

        jLabel22.setText("Fecha *");

        jLabel23.setText("Hora * (HH:mm)");

        jLabel24.setText("Motivo *");

        jLabel25.setText("Prioridad");

        txtCitaHora.setText("09:00");

        cboCitaPrioridad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Baja", "Media", "Alta" }));

        btnProgramarCita.setBackground(new java.awt.Color(29, 152, 149));
        btnProgramarCita.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnProgramarCita.setForeground(new java.awt.Color(255, 255, 255));
        btnProgramarCita.setText("Programar cita");

        btnAtenderCita.setBackground(new java.awt.Color(204, 204, 204));
        btnAtenderCita.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAtenderCita.setForeground(new java.awt.Color(255, 255, 255));
        btnAtenderCita.setText("Atender");
        btnAtenderCita.setEnabled(false);

        btnCancelarCita.setBackground(new java.awt.Color(153, 153, 153));
        btnCancelarCita.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancelarCita.setText("Cancelar cita");
        btnCancelarCita.setEnabled(false);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel9Layout.createSequentialGroup()
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel20)
                            .addComponent(jLabel25)
                            .addComponent(jLabel24)
                            .addComponent(jLabel23)
                            .addComponent(jLabel22)
                            .addComponent(jLabel21))
                        .addGap(26, 26, 26)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cboCitaPaciente, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cboCitaDoctor, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCitaHora)
                            .addComponent(txtCitaMotivo)
                            .addComponent(cboCitaPrioridad, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCitaFecha))))
                .addGap(18, 18, 18))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap(115, Short.MAX_VALUE)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(btnAtenderCita, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnProgramarCita, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(btnCancelarCita, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(1, 1, 1)))
                .addGap(109, 109, 109))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(jLabel19))
                .addGap(50, 50, 50)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(cboCitaPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(cboCitaDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel22)
                    .addComponent(txtCitaFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(txtCitaHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(txtCitaMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel25)
                    .addComponent(cboCitaPrioridad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnProgramarCita)
                .addGap(8, 8, 8)
                .addComponent(btnAtenderCita)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnCancelarCita)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));

        jLabel26.setText("Fecha:");

        jLabel27.setText("Estado:");

        cboFiltroEstadoCita.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "PROGRAMADA", "ATENDIDA", "CANCELADA" }));
        cboFiltroEstadoCita.addActionListener(this::cboFiltroEstadoCitaActionPerformed);

        lblConteoCitas.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblConteoCitas.setText("0 cita (s)");
        lblConteoCitas.setToolTipText("");

        tblCitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblCitas);

        lblDetalleCita.setForeground(new java.awt.Color(153, 153, 153));
        lblDetalleCita.setText("Selecciona una cita para ver el detalle");

        btnHoyCita.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHoyCita.setText("Hoy");

        btnRefrescarCitas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRefrescarCitas.setText("Refrescar");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel10Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 623, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel10Layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(jLabel26)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtFiltroFechaCita, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHoyCita, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel27)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cboFiltroEstadoCita, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 2, Short.MAX_VALUE))
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDetalleCita, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(lblConteoCitas, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnRefrescarCitas)))))
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(txtFiltroFechaCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel27)
                    .addComponent(cboFiltroEstadoCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblConteoCitas)
                    .addComponent(btnHoyCita)
                    .addComponent(btnRefrescarCitas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDetalleCita)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel16)
                            .addComponent(jLabel17))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Citas", jPanel2);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1034, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 511, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Atenciones", jPanel3);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1034, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 511, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Reportes", jPanel4);

        jPanel5.setBackground(new java.awt.Color(6, 75, 72));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("SIGES - Rural");

        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("Centro de Salud Rural Santa Rosa, Chugur, Cajamarca - Perú");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addComponent(jLabel14))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jMenu1.setText("Archivo");
        jMenuBar1.add(jMenu1);

        jMenu2.setText("Ayuda");
        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1034, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane1)
                .addGap(14, 14, 14))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNombresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombresActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombresActionPerformed

    private void cboFiltroEstadoCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboFiltroEstadoCitaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboFiltroEstadoCitaActionPerformed
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FormularioPaciente().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtenderCita;
    private javax.swing.JButton btnCancelarCita;
    private javax.swing.JButton btnHoyCita;
    private javax.swing.JButton btnProgramarCita;
    private javax.swing.JButton btnRefrescarCitas;
    private javax.swing.JComboBox<Object> cboCitaDoctor;
    private javax.swing.JComboBox<Object> cboCitaPaciente;
    private javax.swing.JComboBox<String> cboCitaPrioridad;
    private javax.swing.JComboBox<String> cboFiltroEstadoCita;
    private javax.swing.JComboBox<String> cboSeguro;
    private javax.swing.JComboBox<String> cboSexo;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblConteoCitas;
    private javax.swing.JLabel lblDetalleCita;
    private javax.swing.JTable tblCitas;
    private javax.swing.JTable tblPacientes;
    private javax.swing.JTextField textApellidos;
    private javax.swing.JTextField txtBuscarPacientes;
    private javax.swing.JTextField txtCitaFecha;
    private javax.swing.JTextField txtCitaHora;
    private javax.swing.JTextField txtCitaMotivo;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtDni;
    private javax.swing.JTextField txtFiltroFechaCita;
    private javax.swing.JTextField txtNacimiento;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables

    private void guardarPaciente() {
        try {
            String dni = txtDni.getText();
            String nombres = txtNombres.getText();
            String apellidos = textApellidos.getText();
            String textoFecha = txtNacimiento.getText().trim();
            String sexo = (String) cboSexo.getSelectedItem();
            String telefono = txtTelefono.getText();
            String direccion = txtDireccion.getText();
            String seguro = cboSeguro.getSelectedItem().toString();

            if (textoFecha.isEmpty()) {
                throw new IllegalArgumentException("Debe ingresar la fecha de nacimiento (dd/MM/yyyy).");
            }
            LocalDate fechaNacimiento = LocalDate.parse(textoFecha, FORMATO_FECHA);

            Paciente registrado = pacienteController.registrarPaciente(
                    dni, nombres, apellidos, fechaNacimiento, sexo, telefono, direccion, seguro
            );

            actualizarTablaPacientes();
            cargarCombosCita();
            limpiarFormularioPaciente();

            JOptionPane.showMessageDialog(
                    this,
                    "Paciente registrado correctamente.\n" + registrado.obtenerResumen(),
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Formato de fecha inválido. Use dd/MM/yyyy (ejemplo: 15/05/1995).",
                    "Error de formato",
                    JOptionPane.ERROR_MESSAGE
            );
            txtNacimiento.requestFocus();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error de validación",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void limpiarFormularioPaciente() {
        txtDni.setText("");
        txtNombres.setText("");
        textApellidos.setText("");
        txtNacimiento.setText("");
        cboSexo.setSelectedIndex(0);
        txtTelefono.setText("");
        txtDireccion.setText("");
        cboSeguro.setSelectedIndex(0);
        txtDni.requestFocus();
    }
    
    private void configurarPestanaCitas() {
        // 1. Configurar columnas de la tabla (incluye Código en la col 0 para identificar la cita)
        modeloTablaCitas = new DefaultTableModel(
                new Object[]{"Código", "Hora", "Fecha", "Paciente", "Profesional", "Motivo", "Prioridad", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblCitas.setModel(modeloTablaCitas);

        // Colorear columna "Estado" (índice 7) como en el diseño
        tblCitas.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && value != null) {
                    String estado = value.toString();
                    if (Cita.ESTADO_ATENDIDA.equalsIgnoreCase(estado)) {
                        c.setBackground(new Color(212, 245, 223));
                        c.setForeground(new Color(20, 110, 50));
                    } else if (Cita.ESTADO_CANCELADA.equalsIgnoreCase(estado)) {
                        c.setBackground(new Color(250, 219, 216));
                        c.setForeground(new Color(150, 40, 30));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(new Color(30, 90, 150));
                    }
                }
                return c;
            }
        });

        // 2. Formato protegido en el combo de Pacientes: "Apellidos, Nombres · ****DNI"
        cboCitaPaciente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Paciente p) {
                    setText(p.getApellidos() + ", " + p.getNombres()
                            + " · " + ProteccionDatos.enmascararDni(p.getDni()));
                }
                return this;
            }
        });

        // 3. Valores iniciales
        String hoy = LocalDate.now().format(FORMATO_FECHA);
        txtCitaFecha.setText(hoy);
        txtCitaHora.setText("09:00");
        btnAtenderCita.setEnabled(false);
        btnCancelarCita.setEnabled(false);

        cargarCombosCita();
        actualizarTablaCitas();

        // 4. Eventos de botones y filtros
        btnProgramarCita.addActionListener(e -> programarCita());
        btnCancelarCita.addActionListener(e -> cancelarCitaSeleccionada());
        btnAtenderCita.addActionListener(e -> irAAtenderCitaSeleccionada());

        btnHoyCita.addActionListener(e -> {
            txtFiltroFechaCita.setText(LocalDate.now().format(FORMATO_FECHA));
            actualizarTablaCitas();
        });
        btnRefrescarCitas.addActionListener(e -> {
            txtFiltroFechaCita.setText("");
            cboFiltroEstadoCita.setSelectedIndex(0);
            actualizarTablaCitas();
        });
        cboFiltroEstadoCita.addActionListener(e -> actualizarTablaCitas());

        // Recargar combos automáticamente al entrar a la pestaña Citas
        jTabbedPane1.addChangeListener(e -> {
            if (jTabbedPane1.getSelectedComponent() == jPanel2) {
                cargarCombosCita();
                actualizarTablaCitas();
            }
        });

        // Evento al seleccionar una fila de la tabla de citas
        tblCitas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarSeleccionCita();
            }
        });
    }

    private void cargarCombosCita() {
        Paciente pacSeleccionado = (cboCitaPaciente.getSelectedItem()
                instanceof Paciente p) ? p : null;
        Doctor docSeleccionado = (cboCitaDoctor.getSelectedItem()
                instanceof Doctor d) ? d : null;

        cboCitaPaciente.removeAllItems();
        for (Paciente p : pacienteController.obtenerPacientes()) {
            cboCitaPaciente.addItem(p);
        }
        if (pacSeleccionado != null) {
            cboCitaPaciente.setSelectedItem(pacSeleccionado);
        }

        cboCitaDoctor.removeAllItems();
        for (Doctor d : doctorController.obtenerDoctores()) {
            cboCitaDoctor.addItem(d);
        }
        if (docSeleccionado != null) {
            cboCitaDoctor.setSelectedItem(docSeleccionado);
        }
    }

    private void programarCita() {
        try {
            Paciente paciente = (cboCitaPaciente.getSelectedItem() instanceof 
                    Paciente p) ? p : null;
            Doctor doctor = (cboCitaDoctor.getSelectedItem() instanceof 
                    Doctor d) ? d : null;
            LocalDate fecha = LocalDate.parse(txtCitaFecha.getText().trim(), FORMATO_FECHA);
            LocalTime hora = LocalTime.parse(txtCitaHora.getText().trim(), FORMATO_HORA);
            String motivo = txtCitaMotivo.getText();
            String prioridad = (String) cboCitaPrioridad.getSelectedItem();

            Cita nueva = citaController.programarCita(paciente, doctor, fecha, hora, motivo, prioridad);

            txtCitaMotivo.setText("");
            actualizarTablaCitas();

            JOptionPane.showMessageDialog(
                    this,
                    "Cita programada correctamente.\nCódigo: " + nueva.getCodigo(),
                    "Cita registrada",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Verifique el formato de Fecha (dd/MM/yyyy) y Hora (HH:mm, ej. 09:30).",
                    "Formato inválido",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "No se pudo programar la cita",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void actualizarTablaCitas() {
        modeloTablaCitas.setRowCount(0);
        LocalDate fechaFiltro = null;
        String textoFechaFiltro = txtFiltroFechaCita.getText().trim();
        if (!textoFechaFiltro.isEmpty()) {
            try {
                fechaFiltro = LocalDate.parse(textoFechaFiltro, FORMATO_FECHA);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "La fecha del filtro debe tener formato dd/MM/yyyy (o déjela vacía para ver todas).",
                        "Filtro de fecha", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String estadoFiltro = (String) cboFiltroEstadoCita.getSelectedItem();
        List<Cita> citas = reporteController.filtrarCitas(fechaFiltro, estadoFiltro);

        for (Cita c : citas) {
            modeloTablaCitas.addRow(new Object[]{
                c.getCodigo(),
                c.getHora().format(FORMATO_HORA),
                c.getFecha().format(FORMATO_FECHA),
                c.getPaciente().getApellidos() + ", " + c.getPaciente().getNombres(),
                c.getDoctor().getApellidos() + ", " + c.getDoctor().getNombres(),
                c.getMotivo(),
                c.getPrioridad(),
                c.getEstado()
            });
        }

        lblConteoCitas.setText(citas.size() + " cita(s)");
        lblDetalleCita.setText("Seleccione una cita para ver el detalle.");
        btnAtenderCita.setEnabled(false);
        btnCancelarCita.setEnabled(false);
    }

    private void actualizarSeleccionCita() {
        int fila = tblCitas.getSelectedRow();
        if (fila < 0) {
            btnAtenderCita.setEnabled(false);
            btnCancelarCita.setEnabled(false);
            lblDetalleCita.setText("Seleccione una cita para ver el detalle.");
            return;
        }

        String codigo = modeloTablaCitas.getValueAt(fila, 0).toString();
        String hora = modeloTablaCitas.getValueAt(fila, 1).toString();
        String fecha = modeloTablaCitas.getValueAt(fila, 2).toString();
        String paciente = modeloTablaCitas.getValueAt(fila, 3).toString();
        String motivo = modeloTablaCitas.getValueAt(fila, 5).toString();
        String estado = modeloTablaCitas.getValueAt(fila, 7).toString();

        lblDetalleCita.setText(codigo + " | " + fecha + " " + hora + " | Paciente: " + paciente + " | Motivo: " + motivo);

        boolean esProgramada = Cita.ESTADO_PROGRAMADA.equalsIgnoreCase(estado);
        btnAtenderCita.setEnabled(esProgramada);
        btnCancelarCita.setEnabled(esProgramada);
    }

    private void cancelarCitaSeleccionada() {
        int fila = tblCitas.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String codigo = modeloTablaCitas.getValueAt(fila, 0).toString();
        int confirmar = JOptionPane.showConfirmDialog(
                this,
                "¿Desea cancelar la cita " + codigo + "?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmar == JOptionPane.YES_OPTION) {
            try {
                citaController.cancelarCita(codigo);
                actualizarTablaCitas();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void irAAtenderCitaSeleccionada() {
        int fila = tblCitas.getSelectedRow();
        if (fila < 0) {
            return;
        }

        String codigoCita = modeloTablaCitas.getValueAt(fila, 0).toString();
        String hora = modeloTablaCitas.getValueAt(fila, 1).toString();
        String fecha = modeloTablaCitas.getValueAt(fila, 2).toString();
        String paciente = modeloTablaCitas.getValueAt(fila, 3).toString();
        String profesional = modeloTablaCitas.getValueAt(fila, 4).toString();
        String motivo = modeloTablaCitas.getValueAt(fila, 5).toString();

        JTextField txtDiagnostico = new JTextField(28);
        JTextArea txtObservaciones = new JTextArea(3, 28);
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        JTextArea txtIndicaciones = new JTextArea(3, 28);
        txtIndicaciones.setLineWrap(true);
        txtIndicaciones.setWrapStyleWord(true);

        JPanel panelDialogo = new JPanel(new BorderLayout(0, 10));
        JLabel lblResumenCita = new JLabel(
                "<html><b>Cita:</b> " + codigoCita + " (" + fecha + " " + hora + ")<br>"
                + "<b>Paciente:</b> " + paciente + "<br>"
                + "<b>Profesional:</b> " + profesional + "<br>"
                + "<b>Motivo:</b> " + motivo + "</html>"
        );
        panelDialogo.add(lblResumenCita, BorderLayout.NORTH);

        JPanel panelCampos = new JPanel(new BoxLayout(new JPanel(), BoxLayout.Y_AXIS));
        panelCampos.setLayout(new BoxLayout(panelCampos, BoxLayout.Y_AXIS));

        JPanel pDiag = new JPanel(new BorderLayout(0, 4));
        pDiag.add(new JLabel("Diagnóstico (CIE-10 o descripción) *:"), BorderLayout.NORTH);
        pDiag.add(txtDiagnostico, BorderLayout.CENTER);

        JPanel pObs = new JPanel(new BorderLayout(0, 4));
        pObs.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        pObs.add(new JLabel("Observaciones clínicas:"), BorderLayout.NORTH);
        pObs.add(new JScrollPane(txtObservaciones), BorderLayout.CENTER);

        JPanel pInd = new JPanel(new BorderLayout(0, 4));
        pInd.add(new JLabel("Tratamiento / Indicaciones *:"), BorderLayout.NORTH);
        pInd.add(new JScrollPane(txtIndicaciones), BorderLayout.CENTER);

        panelCampos.add(pDiag);
        panelCampos.add(pObs);
        panelCampos.add(pInd);
        panelDialogo.add(panelCampos, BorderLayout.CENTER);

        while (true) {
            int opcion = JOptionPane.showConfirmDialog(
                    this,
                    panelDialogo,
                    "Registrar atención médica - " + codigoCita,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (opcion != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                Atencion registrada = atencionController.registrarAtencion(
                        codigoCita,
                        txtDiagnostico.getText(),
                        txtObservaciones.getText(),
                        txtIndicaciones.getText()
                );

                actualizarTablaCitas();
                cargarComboPacientesAtencion();
                actualizarTablaAtenciones();

                JOptionPane.showMessageDialog(
                        this,
                        "Atención registrada correctamente.\nCódigo: " + registrada.getCodigo(),
                        "Atención completada",
                        JOptionPane.INFORMATION_MESSAGE
                );

                jTabbedPane1.setSelectedComponent(jPanel3);
                seleccionarAtencionEnTabla(registrada.getCodigo());
                return;

            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Datos incompletos",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void configurarPestanaAtenciones() {
        jPanel3.removeAll();
        jPanel3.setLayout(new BorderLayout(0, 8));
        jPanel3.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // 1. Cabecera
        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("Atenciones e historial");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel lblSubtitulo = new JLabel("Consulta de atenciones por rango de fechas y paciente");
        lblSubtitulo.setForeground(new Color(153, 153, 153));

        cabecera.add(lblTitulo);
        cabecera.add(lblSubtitulo);
        jPanel3.add(cabecera, BorderLayout.NORTH);

        // 2. Barra superior de filtros
        JPanel contenedorPrincipal = new JPanel(new BorderLayout(0, 8));
        contenedorPrincipal.setBackground(Color.WHITE);
        contenedorPrincipal.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

        txtAtencionDesde = new JTextField(9);
        txtAtencionHasta = new JTextField(9);
        cboAtencionPaciente = new JComboBox<>();
        cboAtencionPaciente.setPreferredSize(new Dimension(250, 26));

        cboAtencionPaciente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Paciente p) {
                    setText(p.getApellidos() + ", " + p.getNombres()
                            + " · " + ProteccionDatos.enmascararDni(p.getDni()));
                } else if (value != null) {
                    setText(value.toString());
                }
                return this;
            }
        });

        JButton btnBuscarAtencion = new JButton("Buscar");
        btnBuscarAtencion.setBackground(new Color(29, 152, 149));
        btnBuscarAtencion.setForeground(Color.WHITE);
        btnBuscarAtencion.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JButton btnHoyAtencion = new JButton("Hoy");
        btnHoyAtencion.setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblConteoAtenciones = new JLabel("0 atención(es) · DNI enmascarado");
        lblConteoAtenciones.setForeground(new Color(120, 120, 120));

        JButton btnRefrescarAtencion = new JButton("Refrescar");

        JPanel filtrosIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtrosIzq.setOpaque(false);
        filtrosIzq.add(new JLabel("Desde:"));
        filtrosIzq.add(txtAtencionDesde);
        filtrosIzq.add(new JLabel("Hasta:"));
        filtrosIzq.add(txtAtencionHasta);
        filtrosIzq.add(new JLabel("Paciente:"));
        filtrosIzq.add(cboAtencionPaciente);
        filtrosIzq.add(btnBuscarAtencion);
        filtrosIzq.add(btnHoyAtencion);

        JPanel filtrosDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        filtrosDer.setOpaque(false);
        filtrosDer.add(lblConteoAtenciones);
        filtrosDer.add(btnRefrescarAtencion);

        JPanel barraFiltros = new JPanel(new BorderLayout());
        barraFiltros.setOpaque(false);
        barraFiltros.add(filtrosIzq, BorderLayout.WEST);
        barraFiltros.add(filtrosDer, BorderLayout.EAST);
        contenedorPrincipal.add(barraFiltros, BorderLayout.NORTH);

        // 3. Tabla superior + Panel inferior de detalle (JSplitPane responsivo)
        modeloTablaAtenciones = new DefaultTableModel(
                new Object[]{"Fecha", "Hora", "Paciente", "Profesional", "Diagnóstico", "Tratamiento"}, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblAtenciones = new JTable(modeloTablaAtenciones);
        JScrollPane scrollTabla = new JScrollPane(tblAtenciones);

        JPanel panelDetalle = new JPanel(new BorderLayout(0, 4));
        panelDetalle.setOpaque(false);
        panelDetalle.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        JLabel lblTituloDetalle = new JLabel("Detalle de la atención");
        lblTituloDetalle.setForeground(new Color(90, 90, 90));

        txtDetalleAtencion = new JTextArea(4, 40);
        txtDetalleAtencion.setEditable(false);
        txtDetalleAtencion.setLineWrap(true);
        txtDetalleAtencion.setWrapStyleWord(true);
        txtDetalleAtencion.setText("Seleccione una atención para ver el detalle.");

        panelDetalle.add(lblTituloDetalle, BorderLayout.NORTH);
        panelDetalle.add(new JScrollPane(txtDetalleAtencion), BorderLayout.CENTER);

        JSplitPane splitAtenciones = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTabla, panelDetalle);
        splitAtenciones.setResizeWeight(0.75);
        splitAtenciones.setBorder(null);
        contenedorPrincipal.add(splitAtenciones, BorderLayout.CENTER);

        jPanel3.add(contenedorPrincipal, BorderLayout.CENTER);

        // 4. Eventos
        btnBuscarAtencion.addActionListener(e -> actualizarTablaAtenciones());
        cboAtencionPaciente.addActionListener(e -> actualizarTablaAtenciones());

        btnHoyAtencion.addActionListener(e -> {
            String hoy = LocalDate.now().format(FORMATO_FECHA);
            txtAtencionDesde.setText(hoy);
            txtAtencionHasta.setText(hoy);
            actualizarTablaAtenciones();
        });

        btnRefrescarAtencion.addActionListener(e -> {
            txtAtencionDesde.setText("");
            txtAtencionHasta.setText("");
            if (cboAtencionPaciente.getItemCount() > 0) {
                cboAtencionPaciente.setSelectedIndex(0);
            }
            actualizarTablaAtenciones();
        });

        tblAtenciones.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalleAtencionSeleccionada();
            }
        });

        jTabbedPane1.addChangeListener(e -> {
            if (jTabbedPane1.getSelectedComponent() == jPanel3) {
                cargarComboPacientesAtencion();
                actualizarTablaAtenciones();
            }
        });

        cargarComboPacientesAtencion();
        actualizarTablaAtenciones();
    }

    private void cargarComboPacientesAtencion() {
        Object seleccionPrevia = cboAtencionPaciente.getSelectedItem();
        cboAtencionPaciente.removeAllItems();
        cboAtencionPaciente.addItem("Todos los pacientes");
        for (Paciente p : pacienteController.obtenerPacientes()) {
            cboAtencionPaciente.addItem(p);
        }
        if (seleccionPrevia != null) {
            cboAtencionPaciente.setSelectedItem(seleccionPrevia);
        }
    }

    private void actualizarTablaAtenciones() {
        modeloTablaAtenciones.setRowCount(0);

        LocalDate desde = null;
        LocalDate hasta = null;
        try {
            String txtDesde = txtAtencionDesde.getText().trim();
            String txtHasta = txtAtencionHasta.getText().trim();
            if (!txtDesde.isEmpty()) {
                desde = LocalDate.parse(txtDesde, FORMATO_FECHA);
            }
            if (!txtHasta.isEmpty()) {
                hasta = LocalDate.parse(txtHasta, FORMATO_FECHA);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Use formato dd/MM/yyyy en las fechas Desde / Hasta (o déjelas vacías).",
                    "Formato de fecha", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha 'Desde' no puede ser mayor que la fecha 'Hasta'.",
                    "Rango inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object itemPaciente = cboAtencionPaciente.getSelectedItem();
        Paciente pacienteFiltro = (itemPaciente instanceof Paciente p) ? p : null;
        final LocalDate fDesde = desde;
        final LocalDate fHasta = hasta;

        // Filtrado funcional con Streams por rango de fechas y paciente
        atencionesMostradas = atencionController.obtenerAtenciones().stream()
                .filter(a -> fDesde == null || !a.getCita().getFecha().isBefore(fDesde))
                .filter(a -> fHasta == null || !a.getCita().getFecha().isAfter(fHasta))
                .filter(a -> pacienteFiltro == null
                        || a.getCita().getPaciente().getDni().equals(pacienteFiltro.getDni()))
                .sorted(Comparator.comparing((Atencion a) -> a.getCita().getFecha())
                        .thenComparing(a -> a.getCita().getHora()))
                .collect(Collectors.toList());

        for (Atencion a : atencionesMostradas) {
            Cita c = a.getCita();
            modeloTablaAtenciones.addRow(new Object[]{
                c.getFecha().format(FORMATO_FECHA),
                c.getHora().format(FORMATO_HORA),
                c.getPaciente().getApellidos() + ", " + c.getPaciente().getNombres(),
                c.getDoctor().getApellidos() + ", " + c.getDoctor().getNombres(),
                a.getDiagnostico(),
                a.getIndicaciones()
            });
        }

        lblConteoAtenciones.setText(atencionesMostradas.size() + " atención(es) · DNI enmascarado");
        txtDetalleAtencion.setText("Seleccione una atención para ver el detalle.");
    }

    private void mostrarDetalleAtencionSeleccionada() {
        int fila = tblAtenciones.getSelectedRow();
        if (fila < 0 || fila >= atencionesMostradas.size()) {
            txtDetalleAtencion.setText("Seleccione una atención para ver el detalle.");
            return;
        }

        Atencion a = atencionesMostradas.get(fila);
        Cita c = a.getCita();
        Paciente p = c.getPaciente();
        Doctor d = c.getDoctor();
        String obs = (a.getObservaciones() == null || a.getObservaciones().isBlank())
                ? "Sin observaciones adicionales." : a.getObservaciones();

        txtDetalleAtencion.setText(
                "Atención: " + a.getCodigo() + "  |  Cita origen: " + c.getCodigo()
                + "  |  Fecha y hora: " + c.getFecha().format(FORMATO_FECHA) + " " + c.getHora().format(FORMATO_HORA) + "\n"
                + "Paciente: " + p.getApellidos() + ", " + p.getNombres()
                + " (" + ProteccionDatos.enmascararDni(p.getDni()) + ", " + p.getEdad() + " años, Seguro: " + p.getSeguro() + ")\n"
                + "Profesional: " + d.obtenerResumen() + "  |  Motivo inicial: " + c.getMotivo() + "\n"
                + "Diagnóstico: " + a.getDiagnostico() + "\n"
                + "Observaciones: " + obs + "\n"
                + "Tratamiento / Indicaciones: " + a.getIndicaciones()
        );
        txtDetalleAtencion.setCaretPosition(0);
    }

    private void seleccionarAtencionEnTabla(String codigoAtencion) {
        for (int i = 0; i < atencionesMostradas.size(); i++) {
            if (atencionesMostradas.get(i).getCodigo().equals(codigoAtencion)) {
                tblAtenciones.setRowSelectionInterval(i, i);
                break;
            }
        }
    }
    
    private void configurarLayoutResponsivo() {
        // 1. Ventana principal: Banner arriba (NORTH) + Pestañas ocupando todo el resto (CENTER)
        JPanel raiz = (JPanel) getContentPane();
        raiz.removeAll();
        raiz.setLayout(new BorderLayout(0, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        raiz.add(jPanel5, BorderLayout.NORTH);
        raiz.add(jTabbedPane1, BorderLayout.CENTER);

        // 2. Pestaña Pacientes (jPanel1): Título arriba, Formulario a la izquierda, Tabla expansible al centro
        txtBuscarPacientes.setColumns(20);
        JPanel barraBuscarPac = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barraBuscarPac.setOpaque(false);
        barraBuscarPac.add(jLabel3);
        barraBuscarPac.add(txtBuscarPacientes);

        jPanel7.removeAll();
        jPanel7.setLayout(new BorderLayout(0, 6));
        jPanel7.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        jPanel7.add(barraBuscarPac, BorderLayout.NORTH);
        jPanel7.add(jScrollPane1, BorderLayout.CENTER);

        jPanel1.removeAll();
        jPanel1.setLayout(new BorderLayout(12, 8));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        jPanel1.add(jPanel8, BorderLayout.NORTH);
        jPanel1.add(jPanel6, BorderLayout.WEST);
        jPanel1.add(jPanel7, BorderLayout.CENTER);

        // 3. Pestaña Citas (jPanel2): Cabecera arriba, Formulario a la izquierda, Tabla expansible al centro
        JPanel cabeceraCitas = new JPanel();
        cabeceraCitas.setOpaque(false);
        cabeceraCitas.setLayout(new BoxLayout(cabeceraCitas, BoxLayout.Y_AXIS));
        cabeceraCitas.add(jLabel16);
        cabeceraCitas.add(jLabel17);

        txtFiltroFechaCita.setColumns(9);
        JPanel filtrosIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filtrosIzq.setOpaque(false);
        filtrosIzq.add(jLabel26);
        filtrosIzq.add(txtFiltroFechaCita);
        filtrosIzq.add(btnHoyCita);
        filtrosIzq.add(jLabel27);
        filtrosIzq.add(cboFiltroEstadoCita);

        JPanel filtrosDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        filtrosDer.setOpaque(false);
        filtrosDer.add(lblConteoCitas);
        filtrosDer.add(btnRefrescarCitas);

        JPanel barraFiltrosCitas = new JPanel(new BorderLayout());
        barraFiltrosCitas.setOpaque(false);
        barraFiltrosCitas.add(filtrosIzq, BorderLayout.WEST);
        barraFiltrosCitas.add(filtrosDer, BorderLayout.EAST);

        jPanel10.removeAll();
        jPanel10.setLayout(new BorderLayout(0, 6));
        jPanel10.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        jPanel10.add(barraFiltrosCitas, BorderLayout.NORTH);
        jPanel10.add(jScrollPane2, BorderLayout.CENTER);
        jPanel10.add(lblDetalleCita, BorderLayout.SOUTH);

        jPanel2.removeAll();
        jPanel2.setLayout(new BorderLayout(12, 8));
        jPanel2.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        jPanel2.add(cabeceraCitas, BorderLayout.NORTH);
        jPanel2.add(jPanel9, BorderLayout.WEST);
        jPanel2.add(jPanel10, BorderLayout.CENTER);

        pack();
    }
    
        private void configurarPestanaReportes() {
        jPanel4.removeAll();
        jPanel4.setLayout(new BorderLayout(0, 10));
        jPanel4.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // 1. Cabecera con botón de actualización
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setOpaque(false);

        JPanel textosCabecera = new JPanel();
        textosCabecera.setOpaque(false);
        textosCabecera.setLayout(new BoxLayout(textosCabecera, BoxLayout.Y_AXIS));
        JLabel lblTitulo = new JLabel("Reportes e indicadores");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel lblSubtitulo = new JLabel("Consolidado operativo mediante programación funcional (Streams) y datos protegidos");
        lblSubtitulo.setForeground(new Color(153, 153, 153));
        textosCabecera.add(lblTitulo);
        textosCabecera.add(lblSubtitulo);

        JButton btnActualizar = new JButton("Actualizar indicadores");
        btnActualizar.setBackground(new Color(29, 152, 149));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        panelBoton.setOpaque(false);
        panelBoton.add(btnActualizar);

        barraSuperior.add(textosCabecera, BorderLayout.WEST);
        barraSuperior.add(panelBoton, BorderLayout.EAST);
        jPanel4.add(barraSuperior, BorderLayout.NORTH);

        // 2. Cuerpo central: Tarjetas KPI + Tablas + Resumen
        JPanel cuerpo = new JPanel(new BorderLayout(0, 10));
        cuerpo.setOpaque(false);

        // 2A. Fila de 4 tarjetas KPI
        JPanel filaKpis = new JPanel(new GridLayout(1, 4, 12, 0));
        filaKpis.setOpaque(false);

        lblKpiPacientesValor = new JLabel("0");
        lblKpiPacientesSub = new JLabel("Edad promedio: 0.0 años");
        filaKpis.add(crearTarjetaKpi("Pacientes registrados", lblKpiPacientesValor,
                lblKpiPacientesSub, new Color(6, 75, 72)));

        lblKpiProgramadasValor = new JLabel("0");
        lblKpiProgramadasSub = new JLabel("De 0 cita(s) totales");
        filaKpis.add(crearTarjetaKpi("Citas programadas", lblKpiProgramadasValor,
                lblKpiProgramadasSub, new Color(30, 90, 150)));

        lblKpiAtendidasValor = new JLabel("0");
        JLabel lblSubAtendidas = new JLabel("Consultas con atención cerrada");
        filaKpis.add(crearTarjetaKpi("Atenciones realizadas", lblKpiAtendidasValor,
                lblSubAtendidas, new Color(20, 120, 60)));

        lblKpiCanceladasValor = new JLabel("0");
        JLabel lblSubCanceladas = new JLabel("Citas anuladas / reprogramables");
        filaKpis.add(crearTarjetaKpi("Citas canceladas", lblKpiCanceladasValor,
                lblSubCanceladas, new Color(165, 45, 35)));

        cuerpo.add(filaKpis, BorderLayout.NORTH);

        // 2B. Dos tablas comparativas en paralelo
        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 12, 0));
        panelTablas.setOpaque(false);

        modeloReporteEspecialidades = new DefaultTableModel(
                new Object[]{"Especialidad", "Atenciones", "% Participación"}, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tblRepEsp = new JTable(modeloReporteEspecialidades);
        JPanel cardEsp = new JPanel(new BorderLayout(0, 6));
        cardEsp.setBackground(Color.WHITE);
        cardEsp.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblTitEsp = new JLabel("Atenciones realizadas por especialidad");
        lblTitEsp.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cardEsp.add(lblTitEsp, BorderLayout.NORTH);
        cardEsp.add(new JScrollPane(tblRepEsp), BorderLayout.CENTER);

        modeloReporteDoctores = new DefaultTableModel(
                new Object[]{"Profesional", "Total citas", "Atendidas", "Programadas"}, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tblRepDoc = new JTable(modeloReporteDoctores);
        JPanel cardDoc = new JPanel(new BorderLayout(0, 6));
        cardDoc.setBackground(Color.WHITE);
        cardDoc.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblTitDoc = new JLabel("Carga de citas por profesional médico");
        lblTitDoc.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cardDoc.add(lblTitDoc, BorderLayout.NORTH);
        cardDoc.add(new JScrollPane(tblRepDoc), BorderLayout.CENTER);

        panelTablas.add(cardEsp);
        panelTablas.add(cardDoc);
        cuerpo.add(panelTablas, BorderLayout.CENTER);

        // 2C. Panel inferior de resumen ejecutivo copiable
        JPanel panelResumen = new JPanel(new BorderLayout(8, 6));
        panelResumen.setBackground(Color.WHITE);
        panelResumen.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

        JPanel barraResumen = new JPanel(new BorderLayout());
        barraResumen.setOpaque(false);
        JLabel lblTitResumen = new JLabel("Resumen consolidado de gestión (sin exposición de datos personales)");
        lblTitResumen.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton btnCopiarResumen = new JButton("Copiar resumen");
        barraResumen.add(lblTitResumen, BorderLayout.WEST);
        barraResumen.add(btnCopiarResumen, BorderLayout.EAST);

        txtResumenConsolidado = new JTextArea(4, 50);
        txtResumenConsolidado.setEditable(false);
        txtResumenConsolidado.setLineWrap(true);
        txtResumenConsolidado.setWrapStyleWord(true);

        panelResumen.add(barraResumen, BorderLayout.NORTH);
        panelResumen.add(new JScrollPane(txtResumenConsolidado), BorderLayout.CENTER);
        cuerpo.add(panelResumen, BorderLayout.SOUTH);

        jPanel4.add(cuerpo, BorderLayout.CENTER);

        // 3. Eventos
        btnActualizar.addActionListener(e -> actualizarPestanaReportes());
        btnCopiarResumen.addActionListener(e -> {
            StringSelection sel = new StringSelection(txtResumenConsolidado.getText());
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
            JOptionPane.showMessageDialog(this,
                    "Resumen copiado al portapapeles.",
                    "Reporte listo", JOptionPane.INFORMATION_MESSAGE);
        });

        jTabbedPane1.addChangeListener(e -> {
            if (jTabbedPane1.getSelectedComponent() == jPanel4) {
                actualizarPestanaReportes();
            }
        });

        actualizarPestanaReportes();
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, JLabel lblSub, Color colorValor) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setForeground(new Color(110, 110, 110));
        lblTit.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        lblValor.setForeground(colorValor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 26));

        lblSub.setForeground(new Color(140, 140, 140));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        card.add(lblTit);
        card.add(lblValor);
        card.add(lblSub);
        return card;
    }

    private void actualizarPestanaReportes() {
        int totalPacientes = pacienteController.obtenerPacientes().size();
        double edadPromedio = reporteController.calcularEdadPromedioPacientes();

        List<Cita> todasLasCitas = citaController.obtenerCitas();
        int totalCitas = todasLasCitas.size();
        int programadas = reporteController.filtrarCitasPorEstado(Cita.ESTADO_PROGRAMADA).size();
        int atendidas = reporteController.filtrarCitasPorEstado(Cita.ESTADO_ATENDIDA).size();
        int canceladas = reporteController.filtrarCitasPorEstado(Cita.ESTADO_CANCELADA).size();
        int totalAtenciones = atencionController.obtenerAtenciones().size();

        // Actualizar tarjetas KPI
        lblKpiPacientesValor.setText(String.valueOf(totalPacientes));
        lblKpiPacientesSub.setText(String.format("Edad promedio: %.1f años", edadPromedio));
        lblKpiProgramadasValor.setText(String.valueOf(programadas));
        lblKpiProgramadasSub.setText("De " + totalCitas + " cita(s) totales");
        lblKpiAtendidasValor.setText(String.valueOf(totalAtenciones));
        lblKpiCanceladasValor.setText(String.valueOf(canceladas));

        // Tabla 1: Atenciones por especialidad
        modeloReporteEspecialidades.setRowCount(0);
        Map<String, Long> porEspecialidad = reporteController.contarAtencionesPorEspecialidad();
        for (Especialidad esp : especialidadController.obtenerEspecialidades()) {
            long cant = porEspecialidad.getOrDefault(esp.getNombre(), 0L);
            double porcentaje = (totalAtenciones == 0) ? 0.0 : (cant * 100.0 / totalAtenciones);
            modeloReporteEspecialidades.addRow(new Object[]{
                esp.getNombre(),
                cant,
                String.format("%.1f%%", porcentaje)
            });
        }

        // Tabla 2: Citas por profesional
        modeloReporteDoctores.setRowCount(0);
        Map<String, Long> porDoctor = reporteController.contarCitasPorDoctor();
        for (Doctor d : doctorController.obtenerDoctores()) {
            long totalDoc = porDoctor.getOrDefault(d.obtenerResumen(), 0L);
            long atendidasDoc = todasLasCitas.stream()
                    .filter(c -> c.getDoctor().getCodigo().equals(d.getCodigo()))
                    .filter(c -> Cita.ESTADO_ATENDIDA.equalsIgnoreCase(c.getEstado()))
                    .count();
            long progDoc = todasLasCitas.stream()
                    .filter(c -> c.getDoctor().getCodigo().equals(d.getCodigo()))
                    .filter(Cita::estaProgramada)
                    .count();

            modeloReporteDoctores.addRow(new Object[]{
                "Dr(a). " + d.getApellidos() + ", " + d.getNombres() + " (" + d.getEspecialidad().getNombre() + ")",
                totalDoc,
                atendidasDoc,
                progDoc
            });
        }

        // Resumen consolidado
        txtResumenConsolidado.setText(String.format(
                "REPORTE CONSOLIDADO - CENTRO DE SALUD RURAL SANTA ROSA (%s)%n"
                + "• Padrón activo: %d paciente(s) registrado(s) | Edad promedio del establecimiento: %.1f años.%n"
                + "• Gestión de citas: %d registrada(s) (%d programada(s), %d atendida(s), %d cancelada(s)).%n"
                + "• Historial clínico: %d atención(es) efectiva(s) vinculada(s) a sus citas previas (datos protegidos conforme a Ley N.° 29733).",
                LocalDate.now().format(FORMATO_FECHA),
                totalPacientes, edadPromedio,
                totalCitas, programadas, atendidas, canceladas,
                totalAtenciones
        ));
        txtResumenConsolidado.setCaretPosition(0);
    }
}

