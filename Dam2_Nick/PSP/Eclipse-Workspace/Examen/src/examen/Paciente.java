package examen;

public class Paciente {
	private String nombre;
	private String especialidad;
	private int urgencia;
	public Paciente(String nombre,String especialidad,int urgencia) {
		this.nombre=nombre;
		this.especialidad=especialidad;
		this.urgencia=urgencia;
	}
	public String getEspecialidad() {
		return especialidad;
	}
	public int getUrgencia() {
		return urgencia;
	}
	public String getNombre() {
		return nombre;
	}
}
