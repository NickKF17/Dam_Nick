package Ej2.copy;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class ServidorEj2 {
	public static void main(String[] argv) throws Exception {
		byte[] bufer = new byte[1024];
		DatagramSocket socket = new DatagramSocket(2013);

		int numero = (int) (Math.random() * 100) + 1;
		boolean terminado = false;
		String paquete = "";
		DatagramPacket recibo = null;

		System.out.println("Esperando Datagrama .......... ");

		while (!terminado) {
			recibo = new DatagramPacket(bufer, bufer.length);
			socket.receive(recibo); // Espera y rellena el datagrama

			paquete = new String(recibo.getData(), 0, recibo.getLength()).trim();
			int paquete1 = Integer.parseInt(paquete);

			System.out.println("Numero de Bytes recibidos: " + recibo.getLength());
			System.out.println("Contenido del Paquete    : " + paquete);
			System.out.println("Puerto origen del mensaje: " + recibo.getPort());
			System.out.println("IP de origen             : " + recibo.getAddress());
			System.out.println("Puerto destino del mensaje: " + socket.getLocalPort());

			
			String respuesta = "";
			
					if(numero == paquete1) 
						respuesta="ACIERTO" ;
						else
							respuesta="FALLO";
			byte[] datosRespuesta = respuesta.getBytes();
			DatagramPacket enviar = new DatagramPacket(
					datosRespuesta, datosRespuesta.length, recibo.getAddress(), recibo.getPort());
			socket.send(enviar);

			if (numero == paquete1) {
				terminado = true;
			}
			if (numero < paquete1) {
				System.out.println("tu numero es mayor");
			}else if(numero==paquete1)
				System.out.println("Tu numero es igual");
			else
				System.out.println("Tu numero es menor");
			
		}

		System.out.println("Contenido del Paquete INI   : " + paquete);
		socket.close();
	}
}