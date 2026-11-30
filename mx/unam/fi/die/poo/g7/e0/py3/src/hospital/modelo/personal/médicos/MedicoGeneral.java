// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.médicos;

import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.Paciente;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.PacienteGeneral;

public class MedicoGeneral extends Medico {

  private String consultorio;

  // Constructor
  public MedicoGeneral(String nombre, String cedula, String consultorio) {
    super(nombre, cedula, "General");
    this.consultorio = consultorio;
  }

  // GETTERS

  // Get que retorna la especialidad del médico
  public String getConsultorio() {
    return consultorio;
  }

  // MÉTODOS

  // Método que agrega paciente a la lista de pacientes
  @Override
  public synchronized void agregarPaciente(Paciente paciente) {
    if (paciente == null) {
      return;
    }

    if (paciente instanceof PacienteGeneral) {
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
        "El paciente " + paciente.getNombre() + " no es un paciente general."
      );
    }
  }

  // Método que imprime una solicitud por paciente
  @Override
  public void solicitarPaciente() {
    System.out.println("Solicitud de paciente para el médico " + nombre + ".");
  }

  // Método que imprime las características del paciente
  @Override
  public String toString() {
    return (
      "MedicoGeneral: [Nombre: " +
      nombre +
      ", Cédula: " +
      cedula +
      ", Consultorio: " +
      consultorio +
      ", Número de Pacientes: " +
      noPacientes +
      "]"
    );
  }
}
