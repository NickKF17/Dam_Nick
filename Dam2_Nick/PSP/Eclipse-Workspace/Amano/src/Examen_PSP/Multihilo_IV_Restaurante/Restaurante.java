package Examen_PSP.Multihilo_IV_Restaurante;
/* Es muy importante relacionar bien los objetos en la clase intermadia (en este caso Restaurante)
 * en los métodos como repartir y cocinar.
 * Tienes que identificar los recursos compartidos (variables, arrays, ...) para saber donde utilizar
 * los métodos sincronizados para no provocar conflictos (se meten a la vez en la variable o array y
 * efectuan cambios simultaneamente.
 * */
import java.util.Arrays;

public class Restaurante {
	private String[] barra = { "X", "X", "X", "X", "X" };
	private boolean terminado = false;

	public synchronized void cocinar(String tipo) throws InterruptedException {
		while (this.cogerHueco() == 5) // Si waitea es porque esta lleno
			wait();

		int posicion = this.cogerHueco(); //Encontrar el primer hueco vacio
		barra[posicion] = tipo.charAt(0) + "";

		System.out.println("Preparando una " + tipo.toLowerCase() + "...");
		System.out.println(tipo + " preparada para reparto. " + Arrays.toString(barra));
		notifyAll(); //Siempre al final de un synchronized
	}

	public synchronized void repartir(Repartidor repartidor) throws InterruptedException {
		while (this.devolverPosicion() == 5) //Si esta vacio espera
			wait();

		int posicion = this.devolverPosicion(); //Primera posicion que haya algo
		String especialidad = "";
		
		if (barra[posicion].equals("H")) { //Si es hamburguesa tiene prioridad
			repartidor.setPriority(Thread.MAX_PRIORITY);
			especialidad = "hamburguesa";
		} else
			especialidad = "pipsa";
		
		System.out.print("El repartidor " + repartidor.getNombre() + " ha repartido una " + especialidad + ". ");
		/* Es muy importante relacionar bien los objectos
		 * 
		 * */
		barra[posicion] = "X"; //Volvemos a poner vacio la comida que hemos repartido
		System.out.println(Arrays.toString(barra));

		if (this.devolverPosicion() == 5 && Cocinero.getTerminado()) //Condicion final para decir si el cocinero ha terminado y mandar a dormir a los repartidores
			this.terminado = true;
		
		notifyAll();
	}

	public int cogerHueco() { 
		int posicion = 5;
		for (int i = 0; i < this.barra.length; i++) {
			if (this.barra[i].equals("X"))
				return i; //Corta el bucle y por lo tanto pilla la primera posicion vacia que haya
		}

		return posicion;
	}

	public int devolverPosicion() {
		int posicion = 5;
		for (int i = 0; i < this.barra.length; i++) {
			if (this.barra[i].equals("P") || this.barra[i].equals("H"))
				posicion = i; //Completa el bucle y por lo tanto pilla la ultima posicion vacia que haya
		}

		return posicion;
	}

	public boolean getTerminado() {
		return this.terminado;
	}
}
