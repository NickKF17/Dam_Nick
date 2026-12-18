package Ej2.copy;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class ClienteEJ2 {
	public static void main(String[] argv) throws Exception {
		byte[] bufer = new byte[1024];
		InetAddress destino = InetAddress.getLocalHost();
		int port = 2013;

		boolean acierto = false;

		try (DatagramSocket socket = new DatagramSocket();
				Scanner teclado = new Scanner(System.in)) {

			while (!acierto) {
				System.out.print("Escribe un numero del 1 al 100: ");
				String textoMin = teclado.nextLine().trim(); //Importante el trim
				byte[] mensaje = textoMin.getBytes();

				DatagramPacket envio = new DatagramPacket(mensaje, mensaje.length, destino, port);

				System.out.println("Enviando Datagrama de longitud: " + mensaje.length);
				System.out.println("Host destino : " + destino.getHostName());
				System.out.println("IP Destino   : " + destino.getHostAddress());
				System.out.println("Puerto local del socket: " + socket.getLocalPort());
				System.out.println("Puerto al que envio: " + envio.getPort());

				socket.send(envio);

				DatagramPacket respuestaRecibida = new DatagramPacket(bufer, bufer.length);
				socket.receive(respuestaRecibida);

				String respuestaServidor = new String(
						respuestaRecibida.getData(), 0, respuestaRecibida.getLength()).trim();
				System.out.println("Respuesta del servidor: " + respuestaServidor);

				if ("ACIERTO".equals(respuestaServidor)) {
					acierto = true;
				}
			}
		}
	}
}