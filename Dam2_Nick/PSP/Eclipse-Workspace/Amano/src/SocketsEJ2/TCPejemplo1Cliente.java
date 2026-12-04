package SocketsEJ2;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPejemplo1Cliente {
	public static void main(String[] args) throws Exception {
		String Host = "10.230.99.96"; // "192.168.56.1"; Ordenador que queremos conectar
		int Puerto = 6000;// puerto remoto
		Scanner sc = new Scanner(System.in);

		System.out.println("PROGRAMA CLIENTE INICIADO....");
		Socket Cliente = new Socket(Host, Puerto);

		// CREO FLUJO DE SALIDA AL SERVIDOR
		DataOutputStream flujoSalida = new DataOutputStream(Cliente.getOutputStream());

		// CREO FLUJO DE ENTRADA AL SERVIDOR
		DataInputStream flujoEntrada = new DataInputStream(Cliente.getInputStream());

		System.out.println("Dime tu nombre: ");
		String nombre = sc.nextLine();

		flujoSalida.writeUTF(nombre);

		// EL SERVIDOR ME ENVIA UN MENSAJE
		System.out.println("Recibiendo del SERVIDOR: \n\t" + flujoEntrada.readUTF());

		System.out.println("Texto pasado a mayuscula");
		String texto = sc.nextLine();
		flujoSalida.writeUTF(texto);

		// EL SERVIDOR ME ENVIA UN MENSAJE
		System.out.printf(flujoEntrada.readUTF());

		// CERRAR STREAMS Y SOCKETS
		flujoEntrada.close();
		flujoSalida.close();
		Cliente.close();
	}// main
}//
