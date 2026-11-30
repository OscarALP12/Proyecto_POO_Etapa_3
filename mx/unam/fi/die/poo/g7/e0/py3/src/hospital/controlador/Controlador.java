// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.controlador;

import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.Timer;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.simulación.Simulacion;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.sistema.Sistema;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.vista.Vista;

public class Controlador {

  private final Sistema sistema;
  private final Simulacion simulacion;
  private final Vista vista;

  private Timer timerEventos;
  private int ultimoIndiceEvento = 0;
  private boolean cierreNotificado = false;
  private String directorioBitacorasPorDefecto = "bitacoras";

  public Controlador(Sistema sistema, Simulacion simulacion, Vista vista) {
    this.sistema = sistema;
    this.simulacion = simulacion;
    this.vista = vista;
    configurarTimer();
  }

  // Método para configurar el Timer que refresca periódicamente el estado y los eventos de la simulación
  private void configurarTimer() {
    this.timerEventos = new Timer(200, e -> refrescarEstadoYEventos());
  }

  // Inicializamos el sistema para controlar la simulación y la interacción con la vista
  public void iniciarSimulacion() {
    if (simulacion.isEjecutando()) {
      return;
    }

    ultimoIndiceEvento = 0;
    cierreNotificado = false;
    vista.limpiarEventos();
    vista.setSimulacionEnCurso(true);

    simulacion.iniciar();
    timerEventos.start();
  }

  // Detenemos la simulación y actualizamos la vista en consecuencia
  public void detenerSimulacion() {
    if (!simulacion.isEjecutando()) {
      return;
    }

    vista.mostrarMensaje("Deteniendo simulación...");
    simulacion.detener();
  }

  // Método para exportar la bitácora de la simulación a un archivo de texto
  public void exportarBitacora(String directorioDestino) {
    String ruta = (directorioDestino == null || directorioDestino.isBlank())
        ? directorioBitacorasPorDefecto
        : directorioDestino;

    // Generamos la bitácora en el directorio especificado o en el directorio por defecto
    try {
      File archivo = simulacion.exportarBitacoraTxt(ruta);
      vista.mostrarMensaje("Bitácora exportada en: " + archivo.getAbsolutePath());
    } catch (IllegalStateException | IOException ex) {
      vista.mostrarError("No se pudo exportar la bitácora: " + ex.getMessage());
    }
  }

  // Método para obtener todos los nuevos eventos de la simulación desde el último índice registrado y actualizar la vista en consecuencia (Se va actualizando cada 200 milisegundos mediante el Timer configurado)
  private void refrescarEstadoYEventos() {
    // Obtenemos los nuevos eventos desde el último índice registrado y los mostramos en la vista
    List<String> nuevosEventos = simulacion.obtenerEventosDesde(ultimoIndiceEvento);
    if (!nuevosEventos.isEmpty()) {
      vista.agregarEventos(nuevosEventos);
      ultimoIndiceEvento += nuevosEventos.size();
    }

    // Si la simulación ha terminado y aún no se ha notificado el cierre, actualizamos la vista y detenemos el Timer
    if (!simulacion.isEjecutando() && !cierreNotificado) {
      cierreNotificado = true;
      timerEventos.stop();
      vista.setSimulacionEnCurso(false);

      // Mostramos un mensaje en la vista indicando si la simulación finalizó correctamente o con observaciones (mediante el botón de detener o alguna excepción)
      if (simulacion.isFinalizadaOk()) {
        vista.mostrarMensaje("Simulación finalizada correctamente.");
      } else {
        vista.mostrarMensaje("Simulación finalizada con observaciones o interrupciones.");
      }
    }
  }

  public Sistema getSistema() {
    return sistema;
  }

  public Simulacion getSimulacion() {
    return simulacion;
  }
}