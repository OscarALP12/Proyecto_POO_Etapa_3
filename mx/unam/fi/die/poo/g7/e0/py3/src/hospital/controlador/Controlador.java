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

  private void configurarTimer() {
    this.timerEventos = new Timer(200, e -> refrescarEstadoYEventos());
  }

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

  public void detenerSimulacion() {
    if (!simulacion.isEjecutando()) {
      return;
    }

    vista.mostrarMensaje("Deteniendo simulación...");
    simulacion.detener();
  }

  public void exportarBitacora(String directorioDestino) {
    String ruta = (directorioDestino == null || directorioDestino.isBlank())
        ? directorioBitacorasPorDefecto
        : directorioDestino;

    try {
      File archivo = simulacion.exportarBitacoraTxt(ruta);
      vista.mostrarMensaje("Bitácora exportada en: " + archivo.getAbsolutePath());
    } catch (IllegalStateException | IOException ex) {
      vista.mostrarError("No se pudo exportar la bitácora: " + ex.getMessage());
    }
  }

  private void refrescarEstadoYEventos() {
    List<String> nuevosEventos = simulacion.obtenerEventosDesde(ultimoIndiceEvento);
    if (!nuevosEventos.isEmpty()) {
      vista.agregarEventos(nuevosEventos);
      ultimoIndiceEvento += nuevosEventos.size();
    }

    if (!simulacion.isEjecutando() && !cierreNotificado) {
      cierreNotificado = true;
      timerEventos.stop();
      vista.setSimulacionEnCurso(false);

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