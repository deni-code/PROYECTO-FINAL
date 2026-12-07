/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package proyectoestacionamientocarros;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.*;
import javax.swing.border.TitledBorder;
/**
 *
 * @author devig
 */
public class ProyectoEstacionamientoCarros {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        // Inicia la interfaz gráfica en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            // Crea la instancia de tu clase Parqueo con 2 pisos y 6 espacios por piso por defecto
            Parqueo parqueo = new Parqueo("Parqueo Torre Sur", "Escazú", 2, 6);
            new ParqueoSwingApp(parqueo).setVisible(true);
        });
    }
}

class ParqueoSwingApp extends JFrame implements ActionListener, KeyListener, MouseListener {

    // Referencia directa a tu clase de negocio Parqueo
    private final Parqueo parqueo;

    // Paleta de colores con estética de parqueo (asfalto, concreto y señalización vial)
    private static final Color COLOR_ASFALTO = new Color(30, 36, 43);
    private static final Color COLOR_PANEL = new Color(43, 50, 60);
    private static final Color COLOR_VIAL = new Color(245, 184, 46);
    private static final Color COLOR_TEXTO = new Color(240, 244, 248);

    // Componentes Swing de la interfaz
    private final DefaultListModel<String> vehiculosModel = new DefaultListModel<>();
    private final JList<String> vehiculosList = new JList<>(vehiculosModel);
    private final JTextField placaInput = new JTextField(10);
    private final JComboBox<String> pagoBox = new JComboBox<>(new String[]{"Tarjeta", "Efectivo", "SINPE"});
    private final JComboBox<Integer> tiempoBox = new JComboBox<>(new Integer[]{1, 2, 3, 5, 10, 15, 30});
    private final JRadioButton normalRadio = new JRadioButton("Normal", true);
    private final JRadioButton diariaRadio = new JRadioButton("Reserva Diaria");
    private final JRadioButton mensualRadio = new JRadioButton("Mensual");
    private final JCheckBox finSemanaCheck = new JCheckBox("Fin de semana / Horario Full");
    private final JSlider velocidadSlider = new JSlider(10, 100, 45);
    private final JProgressBar ocupacionBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel("Sistema activo | Ctrl+N: Reporte General | Esc: Limpiar selección");
    private final ParqueoCanvas2D canvasParqueo;

    // Botones principales de operación del parqueo
    private final JButton ingresarButton = new JButton("Registrar Ingreso");
    private final JButton salidaButton = new JButton("Registrar Salida");
    private final JButton configButton = new JButton("Configurar Pisos");
    private final JButton colorButton = new JButton("Color Carril");
    private final JButton reporteButton = new JButton("Ver Reporte");

    // Opciones de la barra de menú
    private final JMenuItem reporteItem = new JMenuItem("Abrir Reporte de Ocupación");
    private final JMenuItem exportarItem = new JMenuItem("Exportar Reporte (.txt)");
    private final JMenuItem configItem = new JMenuItem("Configurar Pisos y Espacios (Admin)");
    private final JMenuItem colorItem = new JMenuItem("Cambiar Color de Señalización");
    private final JMenuItem acercaItem = new JMenuItem("Acerca del Sistema");

    public ParqueoSwingApp(Parqueo parqueo) {
        this.parqueo = parqueo;
        this.canvasParqueo = new ParqueoCanvas2D(parqueo);

        setTitle("Control de Parqueo - " + parqueo.getNombreParqueo() + " (" + parqueo.getUbicacion() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(COLOR_ASFALTO);

        setJMenuBar(createMenuBar());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterLayeredPane(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        cargarDatosIniciales();
        configureDragAndDrop();
        configureKeyBindings();
        attachListeners();
        refrescarVista();
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(COLOR_PANEL);

        JMenu parqueoMenu = new JMenu("Parqueo");
        JMenu vistaMenu = new JMenu("Estética");
        JMenu ayudaMenu = new JMenu("Ayuda");

        parqueoMenu.setForeground(COLOR_TEXTO);
        vistaMenu.setForeground(COLOR_TEXTO);
        ayudaMenu.setForeground(COLOR_TEXTO);

        parqueoMenu.add(reporteItem);
        parqueoMenu.add(exportarItem);
        parqueoMenu.addSeparator();
        parqueoMenu.add(configItem);

        vistaMenu.add(colorItem);
        ayudaMenu.add(acercaItem);

        menuBar.add(parqueoMenu);
        menuBar.add(vistaMenu);
        menuBar.add(ayudaMenu);
        return menuBar;
    }

    private JPanel createTopPanel() {
        JPanel topContainer = new JPanel(new GridLayout(2, 1, 4, 6));
        topContainer.setBackground(COLOR_PANEL);
        topContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_VIAL),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        // Fila 1: Datos del vehículo y modalidad de estadía
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        row1.setOpaque(false);

        row1.add(crearEtiqueta("Placa:"));
        estilizarCampo(placaInput);
        row1.add(placaInput);

        row1.add(crearEtiqueta("Pago:"));
        row1.add(pagoBox);

        row1.add(crearEtiqueta("Días/Horas:"));
        row1.add(tiempoBox);

        finSemanaCheck.setOpaque(false);
        finSemanaCheck.setForeground(COLOR_VIAL);
        row1.add(finSemanaCheck);

        estilizarBoton(ingresarButton, new Color(46, 160, 67), Color.WHITE);
        row1.add(ingresarButton);

        // Fila 2: Tipo de tarifa y acciones sobre vehículos estacionados
        ButtonGroup modalGroup = new ButtonGroup();
        modalGroup.add(normalRadio);
        modalGroup.add(diariaRadio);
        modalGroup.add(mensualRadio);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        row2.setOpaque(false);

        row2.add(crearEtiqueta("Modalidad:"));
        estilizarRadio(normalRadio);
        estilizarRadio(diariaRadio);
        estilizarRadio(mensualRadio);
        row2.add(normalRadio);
        row2.add(diariaRadio);
        row2.add(mensualRadio);

        estilizarBoton(salidaButton, new Color(218, 54, 51), Color.WHITE);
        estilizarBoton(configButton, new Color(72, 82, 96), COLOR_TEXTO);
        estilizarBoton(colorButton, new Color(72, 82, 96), COLOR_TEXTO);
        estilizarBoton(reporteButton, COLOR_VIAL, Color.BLACK);

        row2.add(salidaButton);
        row2.add(configButton);
        row2.add(colorButton);
        row2.add(reporteButton);

        topContainer.add(row1);
        topContainer.add(row2);
        return topContainer;
    }

    private JLayeredPane createCenterLayeredPane() {
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(1000, 460));

        // Panel izquierdo: Lista de vehículos activos
        JPanel leftPanel = new JPanel(new BorderLayout(4, 4));
        leftPanel.setBackground(COLOR_PANEL);
        leftPanel.setBounds(10, 10, 360, 440);
        leftPanel.setBorder(crearBordeVial("Vehículos Estacionados (Doble clic: ticket)"));

        vehiculosList.setBackground(new Color(24, 29, 35));
        vehiculosList.setForeground(COLOR_TEXTO);
        vehiculosList.setSelectionBackground(COLOR_VIAL);
        vehiculosList.setSelectionForeground(Color.BLACK);
        vehiculosList.setFont(new Font("Monospaced", Font.BOLD, 12));

        JScrollPane scroll = new JScrollPane(vehiculosList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(70, 78, 90)));
        leftPanel.add(scroll, BorderLayout.CENTER);

        // Panel derecho: Mapa 2D de pisos/espacios y animación de vehículo
        canvasParqueo.setBounds(385, 10, 620, 440);
        canvasParqueo.setBorder(crearBordeVial("Mapa de Parqueo 2D en Tiempo Real"));

        layeredPane.add(leftPanel, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(canvasParqueo, JLayeredPane.PALETTE_LAYER);

        layeredPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = layeredPane.getWidth();
                int h = layeredPane.getHeight();
                int listWidth = Math.max(270, (int) (w * 0.35));
                leftPanel.setBounds(10, 10, listWidth, Math.max(220, h - 20));
                canvasParqueo.setBounds(listWidth + 20, 10, Math.max(300, w - listWidth - 30), Math.max(220, h - 20));
            }
        });

        return layeredPane;
    }

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(10, 4));
        bottom.setBackground(COLOR_PANEL);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, COLOR_VIAL),
                BorderFactory.createEmptyBorder(6, 12, 8, 12)
        ));

        statusLabel.setForeground(COLOR_TEXTO);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        velocidadSlider.setOpaque(false);
        velocidadSlider.setToolTipText("Velocidad del vehículo en carril");

        ocupacionBar.setStringPainted(true);
        ocupacionBar.setForeground(COLOR_VIAL);
        ocupacionBar.setBackground(COLOR_ASFALTO);

        controls.add(crearEtiqueta("Tránsito 2D:"));
        controls.add(velocidadSlider);
        controls.add(crearEtiqueta("Ocupación:"));
        controls.add(ocupacionBar);

        bottom.add(statusLabel, BorderLayout.WEST);
        bottom.add(controls, BorderLayout.EAST);
        return bottom;
    }

    private void cargarDatosIniciales() {
        // Registra dos vehículos de muestra usando tus métodos de Parqueo
        parqueo.ingresoVeiculo("ABC-123", "Tarjeta", 2);
        parqueo.registrarReservaDiari("XYZ-987", "SINPE", 1, false);
    }

    private void configureDragAndDrop() {
        vehiculosList.setDragEnabled(true);
        vehiculosList.setTransferHandler(new TransferHandler() {
            @Override
            public int getSourceActions(JComponent c) {
                return COPY_OR_MOVE;
            }

            @Override
            protected java.awt.datatransfer.Transferable createTransferable(JComponent c) {
                String selected = vehiculosList.getSelectedValue();
                return selected == null ? null : new StringSelection(selected);
            }
        });
    }

    private void configureKeyBindings() {
        JRootPane root = getRootPane();
        InputMap inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = root.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "abrirReporte");
        actionMap.put("abrirReporte", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirVentanaReporte();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "limpiarSeleccion");
        actionMap.put("limpiarSeleccion", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vehiculosList.clearSelection();
                statusLabel.setText("Selección limpiada (ESC)");
            }
        });
    }

    private void attachListeners() {
        ingresarButton.addActionListener(this);
        salidaButton.addActionListener(this);
        configButton.addActionListener(this);
        colorButton.addActionListener(this);
        reporteButton.addActionListener(this);

        reporteItem.addActionListener(this);
        exportarItem.addActionListener(this);
        configItem.addActionListener(this);
        colorItem.addActionListener(this);
        acercaItem.addActionListener(this);

        placaInput.addKeyListener(this);
        vehiculosList.addMouseListener(this);

        velocidadSlider.addChangeListener(e -> canvasParqueo.setAnimationDelay(110 - velocidadSlider.getValue()));
    }

    private void registrarVehiculo() {
        String placa = placaInput.getText().trim().toUpperCase();
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el número de placa del vehículo.", "Placa requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String formaPago = (String) pagoBox.getSelectedItem();
        int tiempo = (Integer) tiempoBox.getSelectedItem();
        boolean checkActivo = finSemanaCheck.isSelected();
        Vehiculo registrado;

        if (normalRadio.isSelected()) {
            registrado = parqueo.ingresoVeiculo(placa, formaPago, tiempo);
        } else if (diariaRadio.isSelected()) {
            registrado = parqueo.registrarReservaDiari(placa, formaPago, tiempo, checkActivo);
        } else {
            String horario = checkActivo ? "24/7 Completo" : "Diurno (6am - 8pm)";
            registrado = parqueo.registrarReservaMensual(placa, formaPago, tiempo, horario);
        }

        if (registrado == null) {
            JOptionPane.showMessageDialog(this, "No hay espacios disponibles en ningún piso.", "Parqueo Lleno", JOptionPane.ERROR_MESSAGE);
            return;
        }

        placaInput.setText("");
        refrescarVista();
        statusLabel.setText("Ingreso registrado: Placa " + placa + " | Total c/IVA: ₡" + String.format("%.2f", registrado.getMontoTotal()));
    }

    private void registrarSalida() {
        String placa = placaInput.getText().trim().toUpperCase();

        // Si el campo de placa está vacío, toma la placa del ítem seleccionado en la lista
        if (placa.isEmpty() && !vehiculosList.isSelectionEmpty()) {
            String item = vehiculosList.getSelectedValue();
            int inicio = item.indexOf('[') + 1;
            int fin = item.indexOf(']');
            if (inicio > 0 && fin > inicio) {
                placa = item.substring(inicio, fin);
            }
        }

        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un vehículo de la lista o escribe su placa para darle salida.", "Salida de Vehículo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Registrar salida del vehículo con placa " + placa + "?", "Confirmar Salida", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean liberado = parqueo.registraSalidaVehiculo(placa);
            if (liberado) {
                placaInput.setText("");
                refrescarVista();
                statusLabel.setText("Salida completada: Placa " + placa + " liberó su espacio.");
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró un vehículo estacionado con la placa: " + placa, "No encontrado", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void configurarPisosAdmin() {
        String clave = JOptionPane.showInputDialog(this, "Ingrese la contraseña de administrador:", "Acceso Administrativo", JOptionPane.QUESTION_MESSAGE);
        if (clave == null) {
            return;
        }
        if (!parqueo.validarContrasena(clave)) {
            JOptionPane.showMessageDialog(this, "Contraseña incorrecta.", "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String ubi = JOptionPane.showInputDialog(this, "Ubicación del parqueo:", parqueo.getUbicacion());
            if (ubi == null || ubi.trim().isEmpty()) return;

            String pisosStr = JOptionPane.showInputDialog(this, "Cantidad de pisos (1 a 5):", "2");
            if (pisosStr == null) return;

            String espaciosStr = JOptionPane.showInputDialog(this, "Espacios por piso (2 a 12):", "6");
            if (espaciosStr == null) return;

            int pisos = Math.max(1, Math.min(5, Integer.parseInt(pisosStr.trim())));
            int espacios = Math.max(2, Math.min(12, Integer.parseInt(espaciosStr.trim())));

            parqueo.configurarEspacios(ubi.trim(), pisos, espacios);
            setTitle("Control de Parqueo - " + parqueo.getNombreParqueo() + " (" + parqueo.getUbicacion() + ")");
            refrescarVista();
            statusLabel.setText("Configuración actualizada: " + pisos + " pisos de " + espacios + " espacios.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Debe ingresar números válidos.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarColorCarril() {
        Color nuevo = JColorChooser.showDialog(this, "Elige el color del vehículo de patrulla y señalización", canvasParqueo.getAccentColor());
        if (nuevo != null) {
            canvasParqueo.setAccentColor(nuevo);
            statusLabel.setText("Color de señalización 2D actualizado.");
        }
    }

    private void exportarReporteTxt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Reporte_Parqueo.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(parqueo.obtenerReporteOcupacion());
                JOptionPane.showMessageDialog(this, "Reporte exportado en:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar el reporte.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirVentanaReporte() {
        JFrame ventanaReporte = new JFrame("Reporte General - " + parqueo.getNombreParqueo());
        ventanaReporte.setSize(480, 380);
        ventanaReporte.setLocationRelativeTo(this);
        ventanaReporte.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea area = new JTextArea(parqueo.obtenerReporteOcupacion());
        area.setEditable(false);
        area.setBackground(COLOR_ASFALTO);
        area.setForeground(COLOR_TEXTO);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        ventanaReporte.add(new JScrollPane(area), BorderLayout.CENTER);
        ventanaReporte.setVisible(true);
    }

    private void refrescarVista() {
        vehiculosModel.clear();
        int capacidadTotal = 0;
        int ocupadosTotal = 0;

        if (parqueo.estaConfigurado()) {
            Piso[] pisos = parqueo.getPisos();
            for (Piso p : pisos) {
                capacidadTotal += p.getCapacidaMaxima();
                ocupadosTotal += p.getEspaciosOcupados();

                Vehiculo[] espacios = p.getEspacios();
                for (int j = 0; j < espacios.length; j++) {
                    if (espacios[j] != null) {
                        Vehiculo v = espacios[j];
                        vehiculosModel.addElement("P" + p.getNumeroPiso() + "-E" + (j + 1)
                                + " [" + v.getPlaca() + "] " + v.getReserva()
                                + " | ₡" + String.format("%.0f", v.getMontoTotal()));
                    }
                }
            }
        }

        int porcentaje = capacidadTotal == 0 ? 0 : (ocupadosTotal * 100) / capacidadTotal;
        ocupacionBar.setValue(porcentaje);
        ocupacionBar.setString(ocupadosTotal + "/" + capacidadTotal + " (" + porcentaje + "%)");
        canvasParqueo.repaint();
    }

    // Métodos auxiliares para mantener la estética vial uniforme
    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COLOR_TEXTO);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        return lbl;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setBackground(COLOR_ASFALTO);
        campo.setForeground(COLOR_VIAL);
        campo.setCaretColor(COLOR_VIAL);
        campo.setFont(new Font("Monospaced", Font.BOLD, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_VIAL),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));
    }

    private void estilizarBoton(JButton btn, Color fondo, Color texto) {
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    private void estilizarRadio(JRadioButton radio) {
        radio.setOpaque(false);
        radio.setForeground(COLOR_TEXTO);
    }

    private TitledBorder crearBordeVial(String titulo) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_VIAL, 1),
                titulo
        );
        border.setTitleColor(COLOR_VIAL);
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        return border;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == ingresarButton) {
            registrarVehiculo();
        } else if (src == salidaButton) {
            registrarSalida();
        } else if (src == configButton || src == configItem) {
            configurarPisosAdmin();
        } else if (src == colorButton || src == colorItem) {
            cambiarColorCarril();
        } else if (src == reporteButton || src == reporteItem) {
            abrirVentanaReporte();
        } else if (src == exportarItem) {
            exportarReporteTxt();
        } else if (src == acercaItem) {
            JOptionPane.showMessageDialog(this,
                    "Sistema de Gestión de Parqueos\n" + parqueo.getNombreParqueo() + " - " + parqueo.getUbicacion(),
                    "Acerca de", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            registrarVehiculo();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2 && !vehiculosList.isSelectionEmpty()) {
            JOptionPane.showMessageDialog(this, "Ticket activo:\n" + vehiculosList.getSelectedValue(), "Detalle de Vehículo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        statusLabel.setText("Doble clic sobre un vehículo para ver su ticket o pulsa Registrar Salida");
    }

    @Override
    public void mouseExited(MouseEvent e) {
        statusLabel.setText("Sistema activo | Ctrl+N: Reporte General | Esc: Limpiar selección");
    }
}
    
    

