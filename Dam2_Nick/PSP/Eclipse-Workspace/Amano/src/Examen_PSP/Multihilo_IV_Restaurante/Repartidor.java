package Multihilo_IV_Restaurante;

public class Repartidor extends Thread {
	private Restaurante restaurante;
	private String nombre;

	public Repartidor(String nombre, Restaurante restaurante) {
		this.restaurante = restaurante;
		this.nombre = nombre;
	}

	@Override
	public void run() {
		do {
			try {
				this.restaurante.repartir(this);
				
				int random = 0;
				random = (int)(Math.random() * (600-300+1)+300);
				
				sleep(random);
				
			} catch (InterruptedException e) {
				System.out.println(e.getMessage());
			}
		}while(!this.restaurante.getTerminado());
	}

	public String getNombre() {
		return this.nombre;
	}
}
