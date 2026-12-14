package Examen_PSP.Practica_Dinamo;

import java.util.concurrent.Semaphore;

// Extiende de semaforo para que se la Playa se convierta en uno.
public class Playa extends Semaphore {
	private int soldados = 400000;
	private int contador = 0;
	private int tiempoGeneral = 0;
	private int tiempoDia = 0;
	private boolean terminado;

	// Pasamos el dato de los hilos que pueden entar por convertirse en un semáforo.
	public Playa(int hilos) {
		super(hilos);
	}
	
	// Hacemos que la Playa vea los hilos Navio (relación)
	public void rescatar(Navio navio) {
		try {
			this.acquire(); //Inicia el semaforo
			
			// Es el método que efectua cambios en variables compartidas (synchronized).
			this.restarSoldados(navio);

			this.release(); //Termina el semaforo
		} catch (Exception e) {

		}
	}

	// Mandamos el Navio en el constructor para poder asignar la prioridad.
	public synchronized void restarSoldados(Navio navio) {
		this.contador++;
		if (this.tiempoGeneral < (24000 * 6)) {
			int random = 0;
			if (navio.getTipo().equals("Barca")) { //Si es barca le da prioridad
				random = (int) (Math.random() * (400 - 300 + 1) + 300);
				navio.setPriority(Thread.MAX_PRIORITY);
			} else
				random = (int) (Math.random() * (200 - 100 + 1) + 100);

			System.out.println("Han embarcado " + random + " soldados de la playa en " + navio.getTipo());

			this.soldados -= random;

			System.out.println("Quedan " + this.soldados + " soldados en la playa");

			if (this.contador == 7) { //Cada que entra un hilo (Navio) se suma al contador y cuando entran los 7 pasan los milisegundos que hay 
				//en navio y los sumas para llevar la cuenta de los tiempos
				this.contador = 0;
				this.tiempoGeneral += 900;
				this.tiempoDia += 900;
			}

			if (this.tiempoDia >= 24000) {
				System.out.println("Han pasado " + (this.tiempoGeneral / 24000) + " dias de combate");
				this.tiempoDia = 0;
			}
		} else {
			if (this.contador == 7) {//Si han pasado 6 dias y se van los ultimos 7 navios
				this.terminado = true;
				System.out.println("Han pasado " + (this.tiempoGeneral / 24000) + " dias de combate");
				System.out.println("Operación dinamo finalizada");
				System.out.println("Se han salvado " + (400000 - this.soldados) + " soldados en total");
				System.out.println(
						"Se han quedado en la playa " + this.soldados + " que deberian rendirse al ejercito aleman");
			}
		}
	}

	public boolean getTerminado() {
		return this.terminado;
	}
}
