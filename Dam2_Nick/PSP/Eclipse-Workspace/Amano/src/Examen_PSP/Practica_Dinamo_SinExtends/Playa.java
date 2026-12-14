package Examen_PSP.Practica_Dinamo_SinExtends;


import java.util.concurrent.Semaphore;

public class Playa {
	private int soldados = 400000;
	private Semaphore semaforo;
	private int contador = 0;
	private int tiempo = 0;
	private int tiempo2 = 0;
	private boolean terminado;

	public Playa(Semaphore semaforo) {
		this.semaforo = semaforo;
	}

	public void rescatar(Navio navio) {
		try {
			this.semaforo.acquire();

			this.restarSoldados(navio);

			this.semaforo.release();
		} catch (Exception e) {

		}
	}

	public synchronized void restarSoldados(Navio navio) {
		this.contador++;
		if (this.tiempo < (24000 * 6)) {
			int random = 0;
			if (navio.getTipo().equals("Barca")) {
				random = (int) (Math.random() * (400 - 300 + 1) + 300);
				navio.setPriority(Thread.MAX_PRIORITY);
			} else
				random = (int) (Math.random() * (200 - 100 + 1) + 100);

			System.out.println("Han embarcado " + random + " soldados de la playa en " + navio.getTipo());

			this.soldados -= random;

			System.out.println("Quedan " + this.soldados + " soldados en la playa");

			if (this.contador == 7) {
				this.contador = 0;
				this.tiempo += 900;
				this.tiempo2 += 900;
			}

			if (this.tiempo2 >= 24000) {
				System.out.println("Han pasado " + (this.tiempo / 24000) + " dias de combate");
				this.tiempo2 = 0;
			}
		} else {
			if(this.contador == 7) {
				this.terminado = true;
				System.out.println("Han pasado " + (this.tiempo / 24000) + " dias de combate");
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
