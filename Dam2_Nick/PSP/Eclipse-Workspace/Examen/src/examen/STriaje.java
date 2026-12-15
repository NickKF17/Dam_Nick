package examen;

import java.util.ArrayList;

public class STriaje extends Thread {

	private Hospital hospital;

	private static int contador = 0;
	private static boolean terminado = false;

	private ArrayList<Paciente> pacientes = new ArrayList<>();

	public STriaje(Hospital hospital) {
		this.hospital = hospital;

		for (int i = 0; i < 20; i++) {
			String nombre = "Paciente " + i;
			// 1=Medicina general 2=traumatologia 3=cardiologia
			int random = (int) (Math.random() * (3 - 1 + 1) + 1);
			String especialidad = "";
			if (random == 1)
				especialidad += "Medicina General";
			if (random == 2)
				especialidad += "Traumatologia";

			if (random == 3)
				especialidad += "Cardiologia";

			// 1=Poco urgente 5=Muy urgente

			int urgencia = (int) (Math.random() * (5 - 1 + 1) + 1);
			pacientes.add(new Paciente(nombre, especialidad, urgencia));
		}
	}

	@Override
	public void run() {
		do {
			try {
				do {
					this.hospital.asignar(this);
					int random = 0;

					random = (int) (Math.random() * (201));

					sleep(random);
				} while (!pacientes.isEmpty());
			} catch (InterruptedException e) {
				System.out.println(e.getMessage());
			}

		} while (!pacientes.isEmpty());

	}

	public ArrayList<Paciente> getPacientes() {
		return pacientes;
	}

	public ArrayList<Paciente> restarPacientes(int posicion) {
		pacientes.remove(posicion);

		return pacientes;

	}

	public static boolean getTerminado() {
		return terminado;
	}
}
