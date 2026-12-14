package Examen_PSP.Multihilo_IV_Restaurante;

public class Cocinero extends Thread {
	private String tipo;
	private Restaurante restaurante;

	private static int contador = 0;
	private static boolean terminado = false;

	public Cocinero(String tipo, Restaurante restaurante) {
		this.tipo = tipo;
		this.restaurante = restaurante;
	}

	@Override
	public void run() {
		for (int i = 0; i < 15; i++) {
			try {
				this.restaurante.cocinar(this.tipo);
				int random = 0;

				if (this.tipo.equals("Hamburguesa"))
					random = (int) (Math.random() * (301));
				else
					random = (int) (Math.random() * (201));

				sleep(random);
			} catch (InterruptedException e) {
				System.out.println(e.getMessage());
			}
		}

		añadirContador();//Este metodo es importante que sea synchronized porque aunque sea poco probable que se cambie la variable a la vez, si pasase
		// el programa no terminaría nunca.(Que acaben a la vez)
		
		if (contador == 2)
			terminado = true;
	}

	public synchronized void añadirContador() {
		contador++;
	}
	
	public static boolean getTerminado() {
		return terminado;
	}
}
