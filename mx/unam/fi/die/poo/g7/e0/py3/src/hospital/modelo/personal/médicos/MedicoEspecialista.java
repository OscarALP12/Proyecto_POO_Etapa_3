// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.médicos;

import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.Paciente;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.PacienteEspecialidad;

public class MedicoEspecialista extends Medico {

  private String subEspecialidad;

  // Constructor
  public MedicoEspecialista(
    String nombre,
    String cedula,
    String especialidad,
    String subEspecialidad
  ) {
    super(nombre, cedula, especialidad);
    this.subEspecialidad = subEspecialidad;
  }

  // GETTERS

  // Get que retorna la subespecialidad del médico
  public String getSubEspecialidad() {
    return subEspecialidad;
  }

  // MÉTODOS

  // Método que agrega paciente a la lista de pacientes
  @Override
  public synchronized void agregarPaciente(Paciente paciente) {
    if (paciente == null) {
      return;
    }

    if (paciente instanceof PacienteEspecialidad) {
      if (paciente.getEspecialidadAtencion() != null &&
          paciente.getEspecialidadAtencion().equalsIgnoreCase(especialidad)) {
        if (noPacientes < MAX_PACIENTES) {
          if (!listaPacientes.contains(paciente)) {
            listaPacientes.add(paciente);
            noPacientes++;
            if (!colaPacientes.contains(paciente)) {
              colaPacientes.offer(paciente);
            }
            this.notifyAll();
          } else {
            System.out.println(
              "El paciente " +
                paciente.getNombre() +
                " ya está en la lista del médico " +
                nombre +
                "."
            );
          }
        } else {
          System.out.println("La lista de pacientes está llena.");
        }
      } else {
        System.out.println(
          "La especialidad del paciente (" +
            paciente.getEspecialidadAtencion() +
            ") no coincide con la del médico (" +
            especialidad +
            ")."
        );
      }
    } else {
      System.out.println(
        "El paciente " +
          paciente.getNombre() +
          " no es un paciente con especialidad."
      );
    }
  }

  // Método que imprime una solicitud por paciente
  @Override
  public void solicitarPaciente() {
    System.out.println(
      "Solicitud de paciente para el médico " +
        nombre +
        " con especialidad " +
        especialidad +
        "."
    );
  }

  // Método que imprime las características del paciente
  @Override
  public String toString() {
    return (
      "MedicoEspecialista: [Nombre: " +
      nombre +
      ", Cédula: " +
      cedula +
      ", Especialidad: " +
      especialidad +
      ", Subespecialidad: " +
      subEspecialidad +
      ", Número de Pacientes: " +
      noPacientes +
      "]"
    );
  }
}
