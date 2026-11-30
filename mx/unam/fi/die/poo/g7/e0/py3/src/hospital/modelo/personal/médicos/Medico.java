// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.médicos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedList;
import java.util.Queue;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.interfaces.AtencionMedica;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.Paciente;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.sistema.Sistema;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.archivos.Bitacora;

public abstract class Medico implements AtencionMedica, Runnable {

  public static final int MAX_PACIENTES = 10;

  protected String nombre;
  protected String cedula;
  protected String especialidad;
  protected int noPacientes;

  protected Paciente pacienteSiendoConsultado;
  protected List<Paciente> listaPacientes;
  protected Queue<Paciente> colaPacientes = new LinkedList<>();
  protected volatile boolean simulacionActiva = true;
  protected long tiempoConsulta = 2000; // Tiempo de consulta en milisegundos (2 segundos)

  // Constructor
  public Medico(String nombre, String cedula, String especialidad) {
    this.nombre = nombre;
    this.cedula = cedula;
    this.especialidad = especialidad;
    this.noPacientes = 0;
    this.listaPacientes = new ArrayList<>();
    this.pacienteSiendoConsultado = null;
  }

  // GETTERS

  // Get que retorna el nombre
  public String getNombre() {
    return nombre;
  }

  // Get que retorna el número de pacientes
  public synchronized int getNoPacientes() {
    return noPacientes;
  }

  // Get que retorna la cédula del médico
  public String getCedula() {
    return cedula;
  }

  // Get que retorna la especialidad del médico
  public String getEspecialidad() {
    return especialidad;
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

  // Método que registra todo el objeto Medico llamando al método 'registroMedico' del sistema con el objeto entero como argumento
  @Override
  public void registroEnSistema(Sistema sistema) {
    sistema.registroMedico(this);
  }

  // El Método para dar tratamiento se deja de lado ya que contemplamos que el tratamiento lo manejen exclusivamente los enfermeros
  // // Método para dar tratamiento a un paciente después de una consulta
  // @Override
  // public void darTratamiento(Paciente paciente) {
  //   synchronized (this) {
  //     if (listaPacientes.isEmpty()) {
  //       Bitacora.registrarEvento("El Dr. " + nombre + " no tiene pacientes en su lista.");
  //       return;
  //     }
  //     if (pacienteSiendoConsultado != null && !pacienteSiendoConsultado.equals(paciente)) {
  //       Bitacora.registrarEvento(
  //         "El Dr. " + nombre + " se encuentra ocupado atendiendo al paciente " +
  //         pacienteSiendoConsultado.getNombre() + "."
  //       );
  //       return;
  //     }

  //     synchronized (paciente) {
  //       if (paciente.estaEnConsulta()) {
  //         Bitacora.registrarEvento(
  //           "El paciente " + paciente.getNombre() + " aún está en consulta, por lo que debe finalizarla antes del tratamiento."
  //         );
  //         return;
  //       }
  //       if (!paciente.consultaFinalizada()) {
  //         Bitacora.registrarEvento(
  //           "El Dr. " + nombre + " no ha concluido la consulta de " + paciente.getNombre() + "."
  //         );
  //         return;
  //       }
  //       if (paciente.estaEnTratamiento()) {
  //         Bitacora.registrarEvento(
  //           "El paciente " + paciente.getNombre() + " ya se encuentra recibiendo tratamiento."
  //         );
  //         return;
  //       }
  //       paciente.setEnTratamiento(true);
  //     }

  //     if (paciente.equals(this.pacienteSiendoConsultado)) {
  //       this.pacienteSiendoConsultado = null;
  //     }
  //   }

  //   Bitacora.registrarEvento("El Dr. " + nombre + " inicia tratamiento de " + paciente.getNombre() + ".");
  //   try {
  //     Thread.sleep(tiempoConsulta);
  //     synchronized (paciente) {
  //       paciente.setAtencionFinalizada(true);
  //     }
  //     Bitacora.registrarEvento("El Dr. " + nombre + " finaliza tratamiento de " + paciente.getNombre() + ".");
  //     Bitacora.registrarEvento(paciente.getNombre() + " finaliza su atención.");
  //   } catch (InterruptedException e) {
  //     synchronized (paciente) {
  //       paciente.setEnTratamiento(false);
  //     }
  //     Thread.currentThread().interrupt();
  //     Bitacora.registrarEvento("Tratamiento de " + paciente.getNombre() + " interrumpido.");
  //   }
  // }

  // Método para dar consulta a un paciente
  @Override
  public void darConsulta(Paciente paciente) {
    synchronized (this) {
      // Verificamos si el paciente que se quiere consultar está en la lista del médico
      if (!listaPacientes.contains(paciente)) {
        Bitacora.registrarEvento(
          "El paciente " + paciente.getNombre() + " no está en la lista del médico " + nombre + "."
        );
        return;
      }
      // Verificamos si el médico ya está consultando a otro paciente
      if (pacienteSiendoConsultado != null) {
        Bitacora.registrarEvento(
          "El Dr. " + nombre + " ya está consultando a otro paciente."
        );
        return;
      }

      synchronized (paciente) {
        // Verificamos si el paciente ya está en consulta o recibiendo tratamiento antes de iniciar la consulta
        if (paciente.estaEnConsulta()) {
          Bitacora.registrarEvento("El paciente " + paciente.getNombre() + " ya está en consulta.");
          return;
        }
        if (paciente.estaEnTratamiento()) {
          Bitacora.registrarEvento("El paciente " + paciente.getNombre() + " ya está recibiendo tratamiento.");
          return;
        }
        paciente.setEnConsulta(true);
      }

      this.pacienteSiendoConsultado = paciente;
    }

    Bitacora.registrarEvento("Médico " + nombre + " inicia consulta de " + paciente.getNombre() + ".");

    // Simulamos el tiempo que dura la consulta del paciente haciendo que el hilo duerma por 'tiempoConsulta' milisegundos
    try {
      Thread.sleep(tiempoConsulta);
      finalizarConsulta();
    } catch (InterruptedException e) {
      // En caso de que la consulta sea interrumpida, liberamos los recursos y notificamos a otros hilos que puedan estar esperando.
      synchronized (this) {
        if (paciente.equals(this.pacienteSiendoConsultado)) {
          this.pacienteSiendoConsultado = null;
        }
        this.notifyAll();
      }
      synchronized (paciente) {
        paciente.setEnConsulta(false);
      }
      Thread.currentThread().interrupt();
      Bitacora.registrarEvento(
        "Consulta de " + paciente.getNombre() + " con médico " + nombre + " interrumpida."
      );
    }
  }

  // Método para finalizar la consulta del paciente actual
  @Override
  public void finalizarConsulta() {
    Paciente actual;
    synchronized (this) {
      actual = this.pacienteSiendoConsultado;
      if (actual == null) {
        Bitacora.registrarEvento("El Dr. " + nombre + " no está consultando a ningún paciente.");
        return;
      }
      this.pacienteSiendoConsultado = null;
      this.notifyAll();
    }

    synchronized (actual) {
      actual.setEnConsulta(false);
      actual.setConsultaFinalizada(true);
    }

    Bitacora.registrarEvento("Médico " + nombre + " finaliza consulta de " + actual.getNombre() + ".");
    Bitacora.registrarEvento(actual.getNombre() + " requiere tratamiento.");
  }

  // Método para ver los pacientes del médico
  @Override
  public void verListaPacientes() {
    // Ordenamos alfabeticamente de manera descendente 'listaPacientes'
    listaPacientes.sort(Comparator.comparing(Paciente::getNombre).reversed());

    // Imprimimos
    System.out.println("Pacientes a cargo del médico " + nombre + ":");
    for (Paciente paciente : listaPacientes) {
      System.out.println(
        paciente.getNombre() + " (" + paciente.getEspecialidadAtencion() + ")."
      );
    }
  }

  // Método que representa la ejecución del hilo del médico, donde se atienden pacientes de la cola de consultas de manera concurrente.
  @Override
  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      Paciente siguiente = null;

      synchronized (this) {
        // Esperamos mientras la simulación esté activa y no haya pacientes disponibles o el médico esté ocupado.
        while (simulacionActiva && (colaPacientes.isEmpty() || pacienteSiendoConsultado != null)) {
          try {
            this.wait(200);
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
          }
        }

        if (!colaPacientes.isEmpty() && pacienteSiendoConsultado == null) {
          siguiente = colaPacientes.poll(); // Asignamos el siguiente paciente de la cola para ser consultado.
        } else if (!simulacionActiva && colaPacientes.isEmpty() && pacienteSiendoConsultado == null) {
          break;
        }
      }

      if (siguiente != null) {
        darConsulta(siguiente);
      }
    }
  }

  // Método que agrega paciente a la lista de pacientes (abstracto porque va a ser implementado por las subclases)
  public abstract void agregarPaciente(Paciente paciente);

  // Método que imprime una solicitud por paciente (abstracto porque va a ser implementado por las subclases)
  public abstract void solicitarPaciente();

  // Sobreescribimos el método toString para mostrar información del médico (abstracto porque va a ser implementado por las subclases)
  @Override
  public abstract String toString();
}
