// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.simulación;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.archivos.Bitacora;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.Paciente;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.enfermeros.Enfermero;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.médicos.Medico;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.sistema.Sistema;

// Clase en la que se simula la coordinación de tratamientos médicos y de enfermería para los pacientes del sistema hospitalario
public class Simulacion implements Runnable {

  private final Sistema sistema;
  private final List<Thread> hilosPersonal = new ArrayList<>(); // Equipo de hilos correspondientes al personal médico y de enfermería
  private final Set<Paciente> pacientesEncoladosTratamiento = new HashSet<>();

  // Atributos de control de la simulación
  private volatile boolean ejecutando = false;
  private volatile boolean finalizadaOk = false;

  public Simulacion(Sistema sistema) {
    this.sistema = sistema;
  }


  // GETTERS

  // Método que indica si la simulación se está ejecutando
  public boolean isEjecutando() {
    return ejecutando;
  }

  // Método que indica si la simulación finalizó correctamente
  public boolean isFinalizadaOk() {
    return finalizadaOk;
  }

  // Método que obtiene los eventos registrados en la bitácora desde un índice específico en adelante
  public List<String> obtenerEventosDesde(int indice) {
    return Bitacora.obtenerEventosDesde(indice);
  }

  // Método que obtiene el total de eventos registrados en la bitácora
  public int getTotalEventos() {
    return Bitacora.getTotalEventos();
  }

  // MÉTODOS

  // Método que exporta la bitácora de eventos a un archivo de texto en el directorio especificado
  public File exportarBitacoraTxt(String directorioDestino) throws IOException {
    return Bitacora.generarArchivoTxt(directorioDestino, sistema.getPacientes());
  }

  // Método que inicia la simulación, creando y arrancando los hilos correspondientes para médicos y enfermeros, así como el hilo coordinador
  public synchronized void iniciar() {
    if (ejecutando) {
      return;
    }

    // Indicamos a todos los hilos que la simulación ha comenzado
    ejecutando = true;
    finalizadaOk = false;
    hilosPersonal.clear();
    pacientesEncoladosTratamiento.clear();

    Bitacora.iniciarSimulacion();

    // Inicializamos los hilos del personal médico y de enfermería para la simulación
    for (Medico medico : sistema.getMedicos()) {
      medico.iniciarSimulacion();
      Thread hilo = new Thread(medico, "Hilo-Medico-" + medico.getNombre());
      hilosPersonal.add(hilo);
      hilo.start();
    }

    for (Enfermero enfermero : sistema.getEnfermeros()) {
      enfermero.iniciarSimulacion();
      Thread hilo = new Thread(enfermero, "Hilo-Enfermero-" + enfermero.getNombre());
      hilosPersonal.add(hilo);
      hilo.start();
    }

    Thread hiloCoordinador = new Thread(this, "Hilo-Coordinador");
    hiloCoordinador.start();
  }

  // Método que detiene la simulación, finalizando la ejecución de los hilos de médicos y enfermeros
  public void detener() {
    ejecutando = false;

    // Finalizamos la simulación para todos los hilos del personal
    for (Medico medico : sistema.getMedicos()) {
      medico.finalizarSimulacion();
    }
    for (Enfermero enfermero : sistema.getEnfermeros()) {
      enfermero.finalizarSimulacion();
    }
  }

  // Método que verifica si todos los pacientes han finalizado su atención
  @Override
  public void run() {
    try {
      // Se checa continuamente si todos los pacientes han finalizado su atención y se coordinan los tratamientos correspondientes
      while (ejecutando) {
        coordinarTratamientos();

        if (todosLosPacientesFinalizados()) {
          break;
        }

        Thread.sleep(150);
      }

      // Una última pasada por si quedó algún paciente con consulta terminada
      coordinarTratamientos();

      for (Medico medico : sistema.getMedicos()) {
        medico.finalizarSimulacion();
      }
      for (Enfermero enfermero : sistema.getEnfermeros()) {
        enfermero.finalizarSimulacion();
      }

      for (Thread hilo : hilosPersonal) {
        hilo.join();
      }

      finalizadaOk = todosLosPacientesFinalizados();
      Bitacora.finalizarSimulacion(finalizadaOk);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      detener();
      finalizadaOk = false;
      Bitacora.finalizarSimulacion(false);
    } finally {
      ejecutando = false;
    }
  }

  // Método que coordina los tratamientos de los pacientes que están listos para recibir atención de enfermería
  private void coordinarTratamientos() {
    List<Paciente> pacientes = sistema.getPacientes();
    List<Enfermero> enfermeros = sistema.getEnfermeros();

    for (Paciente paciente : pacientes) {
      boolean listoParaTratamiento;
      synchronized (paciente) {
        listoParaTratamiento =
          paciente.consultaFinalizada() &&
          !paciente.estaEnConsulta() &&
          !paciente.estaEnTratamiento() &&
          !paciente.atencionFinalizada();
      }

      if (listoParaTratamiento) {
        synchronized (pacientesEncoladosTratamiento) {
          if (pacientesEncoladosTratamiento.contains(paciente)) {
            continue;
          }
          Enfermero asignado = buscarEnfermeroPara(paciente, enfermeros);
          if (asignado != null) {
            asignado.encolarTratamiento(paciente);
            pacientesEncoladosTratamiento.add(paciente);
          }
        }
      }
    }
  }

  private Enfermero buscarEnfermeroPara(Paciente paciente, List<Enfermero> enfermeros) {
    if (enfermeros.isEmpty()) {
      return null;
    }

    Enfermero mejorCandidato = null;
    int menorCarga = Integer.MAX_VALUE;

    // Se busca el enfermero con menor carga que coincida con la especialidad del paciente
    for (Enfermero enfermero : enfermeros) {
      boolean coincideEspecialidad =
        (enfermero.getEspecialidad() == null ||
        enfermero.getEspecialidad().equalsIgnoreCase("General")) ||
        (enfermero.getEspecialidad() != null &&
        enfermero.getEspecialidad().equalsIgnoreCase(paciente.getEspecialidadAtencion()));

      if (coincideEspecialidad && enfermero.getNoPacientes() < Enfermero.MAX_PACIENTES) {
        int carga = enfermero.getNoPacientes();
        if (carga < menorCarga) {
          menorCarga = carga;
          mejorCandidato = enfermero;
        }
      }
    }

    return mejorCandidato;
  }

  // Método que verifica si todos los pacientes han finalizado su atención
  private boolean todosLosPacientesFinalizados() {
    List<Paciente> pacientes = sistema.getPacientes();
    if (pacientes.isEmpty()) {
      return true;
    }
    // Si la lista de pacientes no está vacía, se procede a verificar si todos han finalizado su atención
    for (Paciente paciente : pacientes) {
      synchronized (paciente) {
        if (!paciente.atencionFinalizada()) {
          return false;
        }
      }
    }
    return true;
  }
}