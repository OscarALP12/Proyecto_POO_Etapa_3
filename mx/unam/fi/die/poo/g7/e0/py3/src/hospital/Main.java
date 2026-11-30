// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital;

import javax.swing.SwingUtilities;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.controlador.Controlador;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.PacienteEspecialidad;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes.PacienteGeneral;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.enfermeros.Enfermero;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.enfermeros.JefeEnfermeria;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.enfermeros.EnfermeroEspecialista;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.médicos.Medico;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.médicos.MedicoEspecialista;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.personal.médicos.MedicoGeneral;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.simulación.Simulacion;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.sistema.Sistema;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.vista.Vista;

public class Main {

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      Sistema sistema = new Sistema("Hospital General");

      // Creamos el personal médico y de enfermería
      Medico medicoGeneral = new MedicoGeneral("Dra. López", "MED-001", "Consultorio General");
      Medico medicoCardio = new MedicoEspecialista("Dr. Ramírez", "MED-002", "Cardiología", "Clínica");

      // Creamos el personal de enfermería utilizando los constructores reales de tus subclases de Enfermero
      Enfermero jefeEnfermeria = new JefeEnfermeria("Lic. Pérez", "ENF-001", "General", "Hospital General");
      Enfermero enfermeroCardio = new EnfermeroEspecialista("Lic. Gómez", "ENF-002", "Cardiología", "Hospital General");
      medicoGeneral.registroEnSistema(sistema);
      sistema.registroMedico(medicoCardio);
      jefeEnfermeria.registroEnSistema(sistema);
      sistema.registroEnfermero(enfermeroCardio);

      // Creamos los pacientes
      PacienteGeneral pacienteGeneral1 = new PacienteGeneral("Sofía Méndez", "Malestar general");
      PacienteGeneral pacienteGeneral2 = new PacienteGeneral("Diego Herrera", "Fiebre");
      PacienteEspecialidad pacienteCardio = new PacienteEspecialidad(
          "Lucía Navarro", "Cardiología", "Taquicardia"
      );

      pacienteGeneral1.registroEnSistema(sistema);
      sistema.registroPaciente(pacienteGeneral2);
      sistema.registroPaciente(pacienteCardio);

      // Asignamos los pacientes a los médicos correspondientes
      sistema.asignarPaciente(pacienteGeneral1, medicoGeneral);
      sistema.asignarPaciente(pacienteGeneral2, medicoGeneral);
      sistema.asignarPaciente(pacienteCardio, medicoCardio);

      // Simulamos el sistema
      Simulacion simulacion = new Simulacion(sistema);
      Vista vista = new Vista(sistema.getNombreHospital());
      Controlador controlador = new Controlador(sistema, simulacion, vista);
      vista.setControlador(controlador);

      vista.setVisible(true);
    });
  }
}