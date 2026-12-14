package Examen_PSP.Practica_Dinamo;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class Main {
	
	public static void main(String[] args) {
		Playa playa = new Playa(7); //La playa es la Cola o Semaforo
		
		ExecutorService executor = Executors.newFixedThreadPool(10);
		
		for(int i=0; i<5; i++) {
			executor.submit(new Navio("Barca", playa));
			executor.submit(new Navio("Lancha", playa));
		}
		
		executor.shutdown();
	}
}
