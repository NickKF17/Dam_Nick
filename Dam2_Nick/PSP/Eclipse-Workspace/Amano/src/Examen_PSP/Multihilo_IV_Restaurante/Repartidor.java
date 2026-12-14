package Examen_PSP.Multihilo_IV_Restaurante;

public class Repartidor extends Thread {
	private Restaurante restaurante;
	private String nombre;

	public Repartidor(String nombre, Restaurante restaurante) {
		this.restaurante = restaurante;
		this.nombre = nombre;
	}

	@Override
	public void run() {//Siempre se hace un override al run para que se ejecute lo que quieres
		do {
			try {
				this.restaurante.repartir(this);//Ejecutar la funcion que quieres
				
				int random = 0;
				random = (int)(Math.random() * (600-300+1)+300);
				
				sleep(random);//Un sleep nunca dentro de un synchronized
				
			} catch (InterruptedException e) {
				System.out.println(e.getMessage());
			}
		}while(!this.restaurante.getTerminado());//Mientras que no se haya terminado la condicion de los hilos Cocinero terminado y Array Vacio
	}

	public String getNombre() {
		return this.nombre;
	}
}
