package examen;

public class EMedicos extends Thread {
	private Hospital hospital;
	private String nombre;

	public EMedicos(String nombre, Hospital hospital) {
		this.hospital = hospital;
		this.nombre = nombre;
	}

	@Override
	public void run() {//Siempre se hace un override al run para que se ejecute lo que quieres
		do {
			try {
				this.hospital.atender(this);//Ejecutar la funcion que quieres
				
				int random = 0;
				random = (int)(Math.random() * (600-300+1)+300);
				
				sleep(random);//Un sleep nunca dentro de un synchronized
				
			} catch (InterruptedException e) {
				System.out.println(e.getMessage());
			}
		}while(!this.hospital.getTerminado());//Mientras que no se haya terminado la condicion de los hilos Cocinero terminado y Array Vacio
	}

	public String getNombre() {
		return this.nombre;
	}
}
