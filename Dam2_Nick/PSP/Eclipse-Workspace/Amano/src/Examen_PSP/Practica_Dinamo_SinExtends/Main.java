package Examen_PSP.Practica_Dinamo_SinExtends;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class Main {
	
	public static void main(String[] args) {
		Semaphore semaforo = new Semaphore(7);
		
		Playa playa = new Playa(semaforo);
		
		ExecutorService executor = Executors.newFixedThreadPool(10);
		
		for(int i=0; i<5; i++) {
			executor.submit(new Navio("Barca", playa));
			executor.submit(new Navio("Lancha", playa));
		}
		
		executor.shutdown();
	}
}
