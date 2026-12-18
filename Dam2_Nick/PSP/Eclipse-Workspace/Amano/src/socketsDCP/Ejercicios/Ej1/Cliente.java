package Ej1;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;



public class Cliente {
	public static void main(String[] argv) throws Exception {
		byte[] bufer = new byte[1024];// bufer para recibir el datagrama
		InetAddress destino = InetAddress.getLocalHost();
		int port = 12345; // puerto al que envio el datagrama
		// byte[] mensaje = new byte[1024];

		Scanner teclado = new Scanner(System.in);
		System.out.print("Escribe el texto a recibir y transformar a Mayúsculas: ");
		String textoMin = teclado.nextLine();
		byte[] mensaje = textoMin.getBytes(); // codifico String a bytes

		// CONSTRUYO EL DATAGRAMA A ENVIAR
		DatagramPacket envio = new DatagramPacket(mensaje, mensaje.length, destino, port);
		DatagramSocket socket = new DatagramSocket();// Puerto local

		System.out.println("Enviando Datagrama de longitud: " + mensaje.length);
		System.out.println("Host destino : " + destino.getHostName());
		System.out.println("IP Destino   : " + destino.getHostAddress());
		System.out.println("Puerto local del socket: " + socket.getLocalPort());
		System.out.println("Puerto al que envio: " + envio.getPort());

		// ENVIO DATAGRAMA
		socket.send(envio);
		
DatagramPacket respuestaRecibida = new DatagramPacket(bufer,bufer.length);
socket.receive(respuestaRecibida);
String respuestaAServidor = new String(respuestaRecibida.getData());

System.out.println("Contenido del Paquete    : " + respuestaAServidor.trim());
		
		socket.close(); // cierro el socket
	}
}
