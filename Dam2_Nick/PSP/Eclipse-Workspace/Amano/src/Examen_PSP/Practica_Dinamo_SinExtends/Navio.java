package Examen_PSP.Practica_Dinamo_SinExtends;


public class Navio extends Thread{
	private String tipo;
	private Playa playa;
	
	public Navio(String tipo, Playa playa) {
		this.tipo = tipo;
		this.playa = playa;
	}
	
	@Override
	public void run() {
		do {
			try {
				Thread.sleep(400);
				
				this.playa.rescatar(this);
				
				Thread.sleep(500);
			} catch (InterruptedException e) {
				System.out.println(e.getMessage());
			}
		} while(!this.playa.getTerminado());
	}

	public String getTipo() {
		return this.tipo;
	}
}
