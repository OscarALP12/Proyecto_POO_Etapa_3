// Importes
package mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.pacientes;

import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.interfaces.AtencionPaciente;
import mx.unam.fi.die.poo.g7.e0.py3.src.hospital.modelo.sistema.Sistema;

public abstract class Paciente implements AtencionPaciente {

  // Atributos protegidos del paciente para que las subclases puedan acceder a ellos directamente
  protected String nombre;
  protected String especialidadAtencion;

  protected volatile boolean enConsulta;
  protected volatile boolean enTratamiento;
  protected volatile boolean consultaFinalizada;
  protected volatile boolean atencionFinalizada;

  // Constructor
  public Paciente(String nombre, String especialidadAtencion) {
    this.nombre = nombre;
    this.especialidadAtencion = especialidadAtencion;
    this.enConsulta = false;
    this.enTratamiento = false;
    this.consultaFinalizada = false;
    this.atencionFinalizada = false;
  }

  // GETTERS

  // Get que retorna el nombre
  public String getNombre() {
    return nombre;
  }

  public String getEspecialidadAtencion() {
    return especialidadAtencion;
  }

  public synchronized boolean estaEnConsulta() {
    return enConsulta;
  }

  public synchronized boolean estaEnTratamiento() {
    return enTratamiento;
  }

  public synchronized boolean consultaFinalizada() {
    return consultaFinalizada;
  }

  public synchronized boolean atencionFinalizada() {
    return atencionFinalizada;
  }

  // SETTERS

  public synchronized void setEnConsulta(boolean enConsulta) {
    this.enConsulta = enConsulta;
    if (this.enConsulta) {
      this.enTratamiento = false;
    }
  }

  public synchronized void setEnTratamiento(boolean enTratamiento) {
    this.enTratamiento = enTratamiento;
    if (this.enTratamiento) {
      this.enConsulta = false;
    }
  }

  public synchronized void setConsultaFinalizada(boolean consultaFinalizada) {
    this.consultaFinalizada = consultaFinalizada;
  }

  public synchronized void setAtencionFinalizada(boolean atencionFinalizada) {
    this.atencionFinalizada = atencionFinalizada;
    if (this.atencionFinalizada) {
      this.enConsulta = false;
      this.enTratamiento = false;
    }
  }

  // MÉTODOS

  // Método que registra todo el objeto Paciente llamando al método 'registroPaciente' del sistema con el objeto entero como argumento
  @Override 
  public void registroEnSistema(Sistema sistema) {
    sistema.registroPaciente(this);
  }

  // Método que muestra un mensaje si el usuario está en tratamiento
  @Override 
  public void verTratamiento() {
    if (estaEnTratamiento()) {
      System.out.println("El paciente " + nombre + " está en tratamiento.");
    } else {
      System.out.println("El paciente " + nombre + " no está en tratamiento.");
    }
  }

  // Método que muestra un mensaje si el usuario está en consulta
  @Override 
  public void verConsulta() {
    if (estaEnConsulta()) {
      System.out.println("El paciente " + nombre + " está en consulta.");
    } else {
      System.out.println("El paciente " + nombre + " no está en consulta.");
    }
  }

  // Método que imprime una solicitud por consulta (abstracto porque va a ser implementado por las subclases)
  @Override 
  public abstract void solicitarConsulta();

  // Sobreescribimos el método toString para mostrar información del paciente (abstracto porque va a ser implementado por las subclases)
  @Override
  public abstract String toString();
}
