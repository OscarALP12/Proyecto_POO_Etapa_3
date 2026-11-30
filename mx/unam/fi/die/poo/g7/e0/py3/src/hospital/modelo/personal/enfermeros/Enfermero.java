// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.enfermeros;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.interfaces.AtencionEnfermero;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.Paciente;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.PacienteEspecialidad;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.sistema.Sistema;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.archivos.Bitacora;

public abstract class Enfermero implements AtencionEnfermero, Runnable {

  public static final int MAX_PACIENTES = 3;

  protected String nombre;
  protected String cedula;
  protected String especialidad;
  protected int noPacientes;

  protected Paciente pacienteSiendoTratado;
  protected List<Paciente> listaPacientes;
  protected Queue<Paciente> colaTratamientos = new LinkedList<>();
  protected volatile boolean simulacionActiva = true;
  protected long tiempoTratamiento = 2000; // Tiempo de tratamiento en milisegundos (2 segundos)
  protected Bitacora bitacora;

  // Constructor
  public Enfermero(String nombre, String cedula, String especialidad) {
    this.nombre = nombre;
    this.cedula = cedula;
    this.especialidad = especialidad;
    this.noPacientes = 0;
    this.listaPacientes = new ArrayList<>();
    this.pacienteSiendoTratado = null;
  }

  // GETTERS

  // Get que retorna el nombre
  public String getNombre() {
    return nombre;
  }

  // Get que retorna la especialidad
  public String getEspecialidad() {
    return especialidad;
  }

  // Get que retorna el número de pacientes
  public synchronized int getNoPacientes() {
    return noPacientes;
  }

  // Get que retorna la cédula del enfermero
  public String getCedula() {
    return cedula;
  }

  // MÉTODOS

  // Método que indica la iniciación de la simulación
  public synchronized void iniciarSimulacion() {
    simulacionActiva = true;
    this.notifyAll(); // Se actualiza el estado a todos los hilos que puedan estar esperando
  }

  // Método que indica la finalización de la simulación
  public synchronized void finalizarSimulacion() {
    simulacionActiva = false;
    this.notifyAll(); // Se actualiza el estado a todos los hilos que puedan estar esperando
  }

  // Método que registra todo el objeto Enfermero llamando al método 'registroEnfermero' del sistema con el objeto entero como argumento
  @Override
  public void registroEnSistema(Sistema sistema) {
    sistema.registroEnfermero(this);
  }

  // Método que indica si el enfermero puede atender al paciente (considerando nuestro flujo un enfermero si puede atender a un paciente general si tiene especialidad "General")
  private boolean puedeAtenderPaciente(Paciente paciente) {
    // Verificamos si el enfermero puede atender al paciente según su especialidad y la del paciente
    if (paciente == null) {
      return false;
    }
    if (paciente instanceof PacienteEspecialidad) {
      return this.especialidad != null &&
          this.especialidad.equalsIgnoreCase(paciente.getEspecialidadAtencion());
    }
    // Paciente general: aceptado si el enfermero es de especialidad "General" o no tiene especialidad restringida
    return this.especialidad == null ||
        this.especialidad.equalsIgnoreCase("General"); // Dan igual las mayúsculas o minúsculas con (equalsIgnoreCase)
  }

  // Método que agrega paciente a la lista de pacientes siendo cuidados
  @Override
  public synchronized void agregarPaciente(Paciente paciente) {
    if (paciente == null) {
      return;
    }

    // Enfermero verifica si puede atender al paciente antes de agregarlo a su lista de pacientes
    if (!puedeAtenderPaciente(paciente)) {
      if (paciente instanceof PacienteEspecialidad) {
        Bitacora.registrarEvento(
          "La especialidad del paciente (" +
            paciente.getEspecialidadAtencion() +
            ") no coincide con la del enfermero (" +
            especialidad +
            ")."
        );
      } else {
        Bitacora.registrarEvento(
          "El enfermero " + nombre + " (" + especialidad + ") no atiende pacientes generales."
        );
      }
      return;
    }

    if (this.noPacientes >= MAX_PACIENTES) {
      Bitacora.registrarEvento(
        "El enfermero " +
          nombre +
          " ya tiene el máximo de " + MAX_PACIENTES + " pacientes a su cargo."
      );
      return;
    }

    if (!this.listaPacientes.contains(paciente)) {
      this.listaPacientes.add(paciente);
      this.noPacientes++;
      this.notifyAll();
    } else {
      Bitacora.registrarEvento(
        "El paciente " +
          paciente.getNombre() +
          " ya está en la lista del enfermero " +
          nombre +
          "."
      );
    }
  }

  // Método para encolar a un paciente en la lista de atención del enfermero, verificando que cumpla con la especialidad y que no se haya alcanzado el máximo de pacientes
  public synchronized void encolarTratamiento(Paciente paciente) {
    if (paciente == null) {
      return;
    }

    // Verificamos si el paciente cumple con la especialidad y tipo de paciente que el enfermero puede atender
    if (!this.listaPacientes.contains(paciente)) {
      if (!puedeAtenderPaciente(paciente)) {
        Bitacora.registrarEvento(
          "No se puede asignar tratamiento de " +
            paciente.getNombre() +
            " al enfermero " +
            nombre +
            " por especialidad/tipo de paciente."
        );
        return;
      }
      // Verificamos si el enfermero ya alcanzó el máximo de pacientes antes de agregar al nuevo paciente
      if (this.noPacientes >= MAX_PACIENTES) {
        Bitacora.registrarEvento(
          "El enfermero " +
            nombre +
            " alcanzó su límite de " + MAX_PACIENTES + " pacientes al encolar tratamiento."
        );
        return;
      }
      this.listaPacientes.add(paciente);
      this.noPacientes++;
    }

    if (!this.colaTratamientos.contains(paciente)) {
      this.colaTratamientos.offer(paciente);
      this.notifyAll();
    }
  }

  // Método para ver los pacientes del enfermero
  @Override
  public void verListaPacientes() {

    // Ordenamos alfabeticamente de manera descendente 'listaPacientes'
    listaPacientes.sort(Comparator.comparing(Paciente::getNombre).reversed());

    // Imprimimos
    System.out.println("Pacientes a cargo del enfermero " + nombre + ":");
    for (Paciente paciente : listaPacientes) {
      System.out.println(
        paciente.getNombre() + " (" + paciente.getEspecialidadAtencion() + ")."
      );
    }
  }

  // Método para dar tratamiento al paciente
  @Override
  public void darTratamiento(Paciente paciente) {
    synchronized (this) {
      if (listaPacientes.isEmpty()) {
        Bitacora.registrarEvento("El enfermero " + nombre + " no tiene pacientes en su lista.");
        return;
      }
      if (!listaPacientes.contains(paciente)) {
        Bitacora.registrarEvento(
          "El paciente " + paciente.getNombre() + " no se encuentra en la lista del enfermero " + nombre + "."
        );
        return;
      }
      if (pacienteSiendoTratado != null && !pacienteSiendoTratado.equals(paciente)) {
        Bitacora.registrarEvento(
          "El enfermero " + nombre + " ya está dando tratamiento a otro paciente."
        );
        return;
      }

      synchronized (paciente) {
        if (paciente.estaEnConsulta()) {
          Bitacora.registrarEvento(
            "El paciente " + paciente.getNombre() + " se encuentra aún en consulta médica."
          );
          return;
        }
        if (!paciente.consultaFinalizada()) {
          Bitacora.registrarEvento(
            "El paciente " + paciente.getNombre() + " aún no concluye su consulta para recibir tratamiento."
          );
          return;
        }
        if (paciente.estaEnTratamiento()) {
          Bitacora.registrarEvento(
            "El paciente " + paciente.getNombre() + " ya se encuentra recibiendo tratamiento."
          );
          return;
        }
        if (paciente.atencionFinalizada()) {
          return;
        }
        paciente.setEnTratamiento(true);
      }

      this.pacienteSiendoTratado = paciente;
    }

    Bitacora.registrarEvento(
      "Enfermero " + nombre + " inicia tratamiento de " + paciente.getNombre() + "."
    );

    try {
      Thread.sleep(tiempoTratamiento);
      synchronized (paciente) {
        paciente.setAtencionFinalizada(true);
      }
      synchronized (this) {
        if (paciente.equals(this.pacienteSiendoTratado)) {
          this.pacienteSiendoTratado = null;
        }
        this.notifyAll();
      }
      Bitacora.registrarEvento(
        "Enfermero " + nombre + " finaliza tratamiento de " + paciente.getNombre() + "."
      );
      Bitacora.registrarEvento(paciente.getNombre() + " finaliza su atención.");
    } catch (InterruptedException e) {
      synchronized (paciente) {
        paciente.setEnTratamiento(false);
      }
      synchronized (this) {
        if (paciente.equals(this.pacienteSiendoTratado)) {
          this.pacienteSiendoTratado = null;
        }
        this.notifyAll();
      }
      Thread.currentThread().interrupt();
      Bitacora.registrarEvento(
        "Tratamiento de " + paciente.getNombre() + " con enfermero " + nombre + " interrumpido."
      );
    }
  }

  // Método que representa la ejecución del hilo del médico, donde se atienden pacientes de la cola de tratamientos de manera concurrente.
  @Override
  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      Paciente siguiente = null;

      synchronized (this) {
        // Esperamos mientras la simulación esté activa y no haya pacientes disponibles o el médico esté ocupado.
        while (simulacionActiva && (colaTratamientos.isEmpty() || pacienteSiendoTratado != null)) {
          try {
            this.wait(200);
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
          }
        }

        if (!colaTratamientos.isEmpty() && pacienteSiendoTratado == null) {
          siguiente = colaTratamientos.poll(); // Asignamos el siguiente paciente de la cola para ser consultado.
        } else if (!simulacionActiva && colaTratamientos.isEmpty() && pacienteSiendoTratado == null) {
          break;
        }
      }

      if (siguiente != null) {
        darTratamiento(siguiente);
      }
    }
  }

  // Sobreescribimos el método toString para mostrar información del enfermero (abstracto porque va a ser implementado por las subclases)
  @Override
  public abstract String toString();
}
