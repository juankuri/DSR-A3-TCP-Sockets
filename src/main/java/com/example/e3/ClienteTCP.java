package com.example.e3;

import java.io.*;
import java.net.*;

class ClienteTCP {

    private static final int _PUERTO = 1234;

    public static void main(String args[]) {

        // Leemos el primer parámetro donde debe ir la IP del servidor
        InetAddress ipServidor = null;

        try {
            ipServidor = InetAddress.getByName(args[0]);
        } catch (UnknownHostException uhe) {
            System.err.println("Host no encontrado: " + uhe);
            System.exit(-1);
        }

        // Para cada uno de los argumentos
        for (int n = 1; n < args.length; n++) {

            Socket socketCliente = null;

            DataInputStream datosRecepcion = null;
            DataOutputStream datosEnvio = null;

            try {

                // Convertimos el texto en número
                int numero = Integer.parseInt(args[n]);

                // Creamos el socket
                socketCliente = new Socket(ipServidor, _PUERTO);

                // Extraemos los streams
                datosRecepcion = new DataInputStream(socketCliente.getInputStream());
                datosEnvio = new DataOutputStream(socketCliente.getOutputStream());

                // Enviamos el número
                datosEnvio.writeInt(numero);

                // Leemos el resultado
                long resultado = datosRecepcion.readLong();

                // Mostramos en pantalla
                System.out.println("Solicitud = " + numero + "\tResultado = " + resultado);

                // Cerramos streams
                datosRecepcion.close();
                datosEnvio.close();

            } catch (Exception e) {
                System.err.println("Se ha producido la excepción: " + e);
            }

            try {
                if (socketCliente != null)
                    socketCliente.close();
            } catch (IOException ioe) {
                System.err.println("Error al cerrar el socket: " + ioe);
            }
        }
    }
}