// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.archivos;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.Paciente;

public class Bitacora {

  private static final List<String> eventos = new ArrayList<>();
  private static final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss");
  private static final DateTimeFormatter formatoFechaHora = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static final DateTimeFormatter formatoNombreArchivo = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

  private static LocalDateTime inicioSimulacion;
  private static LocalDateTime finSimulacion;
  private static boolean simulacionFinalizadaCorrectamente;

  // Método que inicia la simulación, registrando el evento correspondiente y estableciendo el estado inicial de la simulación.
  public static synchronized void iniciarSimulacion() {
    eventos.clear();
    inicioSimulacion = LocalDateTime.now();
    finSimulacion = null;
    simulacionFinalizadaCorrectamente = false;
    registrarEvento("Iniciando simulación hospitalaria...");
  }

  // Método que finaliza la simulación, registrando el evento correspondiente y actualizando el estado de la simulación. El parámetro 'exitosa' indica si la simulación terminó correctamente.
  public static synchronized void finalizarSimulacion(boolean exitosa) {
    finSimulacion = LocalDateTime.now();
    simulacionFinalizadaCorrectamente = exitosa;
    if (exitosa) {
      registrarEvento("Simulación finalizada con éxito.");
    } else {
      registrarEvento("Simulación finalizada con errores.");
    }
  }

  // Método que registra un evento en la bitácora con la hora actual y el mensaje proporcionado.
  public static synchronized void registrarEvento(String mensaje) {
    String hora = LocalDateTime.now().format(Bitacora.formatoHora);
    eventos.add("[" + hora + "] " + mensaje);
  }

  // Método que retorna la lista completa de eventos registrados en la bitácora.
  public static synchronized List<String> obtenerEventosDesde(int indiceInicio) {
    if (indiceInicio < 0 || indiceInicio >= eventos.size()) {
      return new ArrayList<>();
    }
    return new ArrayList<>(eventos.subList(indiceInicio, eventos.size()));
  }

  // Método que retorna el número total de eventos registrados en la bitácora.
  public static synchronized int getTotalEventos() {
    return eventos.size();
  }

  // Método que indica si la simulación ha finalizado correctamente. Retorna true si la simulación terminó sin errores, false en caso contrario.
  public static synchronized boolean isSimulacionFinalizadaCorrectamente() {
    return simulacionFinalizadaCorrectamente;
  }

  // Método que genera un archivo de bitácora en formato TXT con los eventos de la simulación y el estado de los pacientes.
  public static synchronized File generarArchivoTxt(String directorioDestino, List<Paciente> pacientes)
      throws IllegalStateException, IOException {
    if (!simulacionFinalizadaCorrectamente || inicioSimulacion == null || finSimulacion == null) {
      throw new IllegalStateException(
        "No se puede generar la bitácora porque la simulación aún no ha finalizado satisfactoriamente."
      );
    }

    File carpeta = new File(directorioDestino);
    if (!carpeta.exists() && !carpeta.mkdirs()) {
      throw new IOException("No se pudo crear o acceder al directorio destino de las bitácoras: " + directorioDestino);
    }

    // Obtenemos la marca de tiempo para el nombre del archivo a partir de la fecha y hora de finalización de la simulación.
    String marcaArchivo = finSimulacion.format(Bitacora.formatoNombreArchivo);
    File archivo = new File(carpeta, "bitacora_" + marcaArchivo + ".txt");

    // Contar el número de pacientes que han sido atendidos correctamente en la simulación antes de generar la bitácora.
    int atendidos = 0;
    if (pacientes != null) {
      for (Paciente p : pacientes) {
        if (p.atencionFinalizada()) {
          atendidos++;
        }
      }
    }

    // Registrar en la bitácora el número de pacientes atendidos correctamente.
    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8)
    )) {
      writer.write("=== BITÁCORA DE SIMULACIÓN HOSPITALARIA ===");
      writer.newLine();
      writer.write("Fecha y hora de inicio: " + inicioSimulacion.format(formatoFechaHora));
      writer.newLine();
      writer.write("Fecha y hora de finalización: " + finSimulacion.format(formatoFechaHora));
      writer.newLine();
      writer.write("--- EVENTOS REGISTRADOS DURANTE LA SIMULACIÓN ---");
      writer.newLine();

      for (String evento : eventos) {
        writer.write(evento);
        writer.newLine();
      }

      writer.newLine();
      writer.write("--- RESUMEN DE PACIENTES ---");
      writer.newLine();
      int totalPacientes = (pacientes != null) ? pacientes.size() : 0;
      writer.write("Pacientes atendidos: " + atendidos + "/" + totalPacientes);
      writer.newLine();

      // Enseñamos el estado de cada paciente individualmente en el resumen de pacientes.
      if (pacientes != null) {
        for (Paciente p : pacientes) {
          String estado = p.atencionFinalizada()
              ? "Atención finalizada"
              : (p.estaEnTratamiento() ? "En tratamiento" : (p.estaEnConsulta() ? "En consulta" : "Pendiente"));
          writer.write("- " + p.getNombre() + " (" + p.getEspecialidadAtencion() + "): " + estado);
          writer.newLine();
        }
      }

      // Cerramos el escritor para asegurarnos de que todos los datos se escriban correctamente en el archivo.
      writer.flush();
    }

    return archivo;
  }
}