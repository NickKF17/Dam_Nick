package examen;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
	
	public static void main(String[] args) {//En el main solo se meten Lo que creas al FixedThreadPool
		Hospital h = new Hospital();
		
		STriaje c1 = new STriaje(h);
		
		EMedicos m1 = new EMedicos("Medicina General", h);
		EMedicos m2 = new EMedicos("Traumatologia", h);
		EMedicos m3 = new EMedicos("Cardiologia", h);
		
		
		ExecutorService executor = Executors.newFixedThreadPool(4);//
		
		executor.submit(c1);
	
		executor.submit(m1);
		executor.submit(m2);
		executor.submit(m3);

		
		executor.shutdown();
	}
}
