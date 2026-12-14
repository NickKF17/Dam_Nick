package examen;
import java.time.Instant;
import java.util.ArrayList;
/* Es muy importante relacionar bien los objetos en la clase intermadia (en este caso Restaurante)
 * en los métodos como repartir y cocinar.
 * Tienes que identificar los recursos compartidos (variables, arrays, ...) para saber donde utilizar
 * los métodos sincronizados para no provocar conflictos (se meten a la vez en la variable o array y
 * efectuan cambios simultaneamente.
 * */
import java.util.Arrays;

public class Hospital {
	private boolean terminado = false;
	private int contador=0;
	private int contadorm=0;
	private String[]boxes= {"","",""};
	
	public synchronized void asignar(STriaje STriaje) throws InterruptedException {
		if(contador==0) {
			contador++;
		System.out.println("Soy Triaje y tenemos los siguientes pacientes para tratar");
		System.out.println(Instant.now());
		
		for(Paciente paciente: STriaje.getPacientes()) {
			System.out.println(paciente.getNombre()+" - " +paciente.getEspecialidad()+" - "+paciente.getUrgencia());
		}}
		
		while (this.cogerHueco() == 3) // Si waitea es porque esta lleno
			wait();
		System.out.println("TRIAJE => No hay box libre. ME ESPERO");

		int posicion = this.cogerHueco(); //Encontrar el primer hueco vacio
		boxes[posicion] = STriaje.getPacientes().get(posicion).getEspecialidad().charAt(0) + "";
		System.out.println("TRIAJE => Se asigna al "+ STriaje.getPacientes().get(posicion).getNombre()+ " de especialidad "+  STriaje.getPacientes().get(posicion).getEspecialidad() + " con prioridad "+  STriaje.getPacientes().get(posicion).getUrgencia());
		STriaje.restarPacientes(posicion);

		notifyAll(); //Siempre al final de un synchronized
	}


	public synchronized void atender(EMedicos Emedicos) throws InterruptedException {
		while (this.devolverPosicion() == 3) //Si esta vacio espera
			wait();

		int posicion = this.devolverPosicion(); //Primera posicion que haya algo	
	
		if(contadorm<3) {
			contadorm++;
		System.out.println("Soy el equipo Medico de "+Emedicos.getNombre()+" y me pongo a Atender pacientes");
		System.out.println(Instant.now());
		}
		/* Es muy importante relacionar bien los objectos
		 * 
		 * */
		
		boxes[posicion] = ""; //Volvemos a poner vacio la comida que hemos repartido
		System.out.println(Arrays.toString(boxes));

		if (this.devolverPosicion() == 3 && STriaje.getTerminado()) 
			this.terminado = true;
		
		notifyAll();
	}

	public int cogerHueco() { 
		int posicion = 3;
		for (int i = 0; i < this.boxes.length; i++) {
			if (this.boxes[i].isEmpty())
				return i; //Corta el bucle y por lo tanto pilla la primera posicion vacia que haya
		}

		return posicion;
	}

	public int devolverPosicion() {
		int posicion = 3;
		for (int i = 0; i < this.boxes.length; i++) {
			if (this.boxes[i].equals("M") || this.boxes[i].equals("T")|| this.boxes[i].equals("C"))
				posicion = i; //Completa el bucle y por lo tanto pilla la ultima posicion vacia que haya
		}

		return posicion;
	}

	public boolean getTerminado() {
		return this.terminado;
	}
}
