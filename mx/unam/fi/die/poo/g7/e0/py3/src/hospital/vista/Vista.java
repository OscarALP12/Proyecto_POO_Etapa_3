// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.controlador.Controlador;

public class Vista extends JFrame {

  private Controlador controlador;

  // Creamos los componentes de la interfaz de usuario: botones de control, etiqueta de estado y área de texto con los eventos
  private final JButton btnIniciar = new JButton("Iniciar simulación");
  private final JButton btnDetener = new JButton("Detener");
  private final JButton btnExportar = new JButton("Exportar bitácora");
  private final JLabel lblEstado = new JLabel("Estado: Lista");
  private final JTextArea areaEventos = new JTextArea();

  // Constructor de la vista que recibe el título del hospital y configura la interfaz de usuario incluyendo los componentes y las acciones asociadas
  public Vista(String tituloHospital) {
    super("Simulación Hospitalaria - " + tituloHospital);
    inicializarComponentes();
    configurarAcciones();
  }

  public void setControlador(Controlador controlador) {
    this.controlador = controlador;
  }

  // Método para inicializar los componentes de la interfaz de usuario y configurar el diseño de la ventana
  private void inicializarComponentes() {
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(760, 500);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout(10, 10));

    // Header con los botones de control
    JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    panelControles.setBorder(BorderFactory.createEmptyBorder(5, 8, 0, 8));
    btnDetener.setEnabled(false);
    btnExportar.setEnabled(false);

    panelControles.add(btnIniciar);
    panelControles.add(btnDetener);
    panelControles.add(btnExportar);
    add(panelControles, BorderLayout.NORTH);

    // Body con la bitácora en vivo
    areaEventos.setEditable(false);
    areaEventos.setFont(new Font("Monospaced", Font.PLAIN, 13));
    areaEventos.setLineWrap(true);
    areaEventos.setWrapStyleWord(true);

    JScrollPane scrollEventos = new JScrollPane(areaEventos);
    scrollEventos.setBorder(
      BorderFactory.createTitledBorder("Bitácora de eventos de la simulación")
    );
    add(scrollEventos, BorderLayout.CENTER);

    // Footer con la barra de estado actual
    JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
    panelEstado.add(lblEstado);
    add(panelEstado, BorderLayout.SOUTH);
  }

  // Método para configurar las acciones de los botones de la interfaz de usuario
  private void configurarAcciones() {
    // Acción para el botón de iniciar simulación
    btnIniciar.addActionListener(e -> {
      if (controlador != null) {
        controlador.iniciarSimulacion();
      }
    });

    // Acción para el botón de detener simulación
    btnDetener.addActionListener(e -> {
      if (controlador != null) {
        controlador.detenerSimulacion();
      }
    });

    // Acción para el botón de exportar bitácora
    btnExportar.addActionListener(e -> {
      if (controlador != null) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar carpeta para guardar la bitácora");
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int opcion = selector.showSaveDialog(this);
        String ruta = (opcion == JFileChooser.APPROVE_OPTION && selector.getSelectedFile() != null)
            ? selector.getSelectedFile().getAbsolutePath()
            : "bitacoras";
        controlador.exportarBitacora(ruta);
      }
    });
  }

  public void limpiarEventos() {
    SwingUtilities.invokeLater(() -> areaEventos.setText(""));
  }

  public void agregarEventos(List<String> eventos) {
    if (eventos == null || eventos.isEmpty()) {
      return;
    }
    SwingUtilities.invokeLater(() -> {
      for (String evento : eventos) {
        areaEventos.append(evento + System.lineSeparator());
      }
      areaEventos.setCaretPosition(areaEventos.getDocument().getLength());
    });
  }

  public void setSimulacionEnCurso(boolean enCurso) {
    SwingUtilities.invokeLater(() -> {
      btnIniciar.setEnabled(!enCurso);
      btnDetener.setEnabled(enCurso);
      btnExportar.setEnabled(!enCurso && !areaEventos.getText().isBlank());
      lblEstado.setText(enCurso ? "Estado: En ejecución..." : "Estado: Finalizada");
    });
  }

  public void mostrarMensaje(String mensaje) {
    SwingUtilities.invokeLater(() -> {
      lblEstado.setText("Estado: " + mensaje);
      JOptionPane.showMessageDialog(
        this,
        mensaje,
        "Información",
        JOptionPane.INFORMATION_MESSAGE
      );
    });
  }

  public void mostrarError(String error) {
    SwingUtilities.invokeLater(() ->
      JOptionPane.showMessageDialog(
        this,
        error,
        "Error",
        JOptionPane.ERROR_MESSAGE
      )
    );
  }
}