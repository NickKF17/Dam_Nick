package Examen_PSP.Multihilo_IV_Restaurante;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
	
	public static void main(String[] args) {//En el main solo se meten Lo que creas al FixedThreadPool
		Restaurante r = new Restaurante();
		
		Cocinero c1 = new Cocinero("Hamburguesa", r);
		Cocinero c2 = new Cocinero("Pipsa", r);
		
		Repartidor r1 = new Repartidor("Fresa", r);
		Repartidor r2 = new Repartidor("Arandano", r);
		Repartidor r3 = new Repartidor("Calabaza", r);
		Repartidor r4 = new Repartidor("Manzana", r);
		
		ExecutorService executor = Executors.newFixedThreadPool(6);//
		
		executor.submit(c1);
		executor.submit(c2);
		executor.submit(r1);
		executor.submit(r2);
		executor.submit(r3);
		executor.submit(r4);
		
		executor.shutdown();
	}
}
