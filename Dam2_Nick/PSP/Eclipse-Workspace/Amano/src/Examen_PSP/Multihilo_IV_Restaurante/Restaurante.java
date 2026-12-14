package Multihilo_IV_Restaurante;

import java.util.Arrays;

public class Restaurante {
	private String[] barra = { "X", "X", "X", "X", "X" };
	private boolean terminado = false;

	public synchronized void cocinar(String tipo) throws InterruptedException {
		while (this.cogerHueco() == 5)
			wait();

		int posicion = this.cogerHueco();
		barra[posicion] = tipo.charAt(0) + "";

		System.out.println("Preparando una " + tipo.toLowerCase() + "...");
		System.out.println(tipo + " preparada para reparto. " + Arrays.toString(barra));
		notifyAll();
	}

	public synchronized void repartir(Repartidor repartidor) throws InterruptedException {
		while (this.devolverPosicion() == 5)
			wait();

		int posicion = this.devolverPosicion();
		String especialidad = "";
		
		if (barra[posicion].equals("H")) {
			repartidor.setPriority(Thread.MAX_PRIORITY);
			especialidad = "hamburguesa";
		} else
			especialidad = "pipsa";
		
		System.out.print("El repartidor " + repartidor.getNombre() + " ha repartido una " + especialidad + ". ");
		
		barra[posicion] = "X";
		System.out.println(Arrays.toString(barra));

		if (this.devolverPosicion() == 5 && Cocinero.getTerminado())
			this.terminado = true;
		
		notifyAll();
	}

	public int cogerHueco() {
		int posicion = 5;
		for (int i = 0; i < this.barra.length; i++) {
			if (this.barra[i].equals("X"))
				return i;
		}

		return posicion;
	}

	public int devolverPosicion() {
		int posicion = 5;
		for (int i = 0; i < this.barra.length; i++) {
			if (this.barra[i].equals("P") || this.barra[i].equals("H"))
				posicion = i;
		}

		return posicion;
	}

	public boolean getTerminado() {
		return this.terminado;
	}
}
