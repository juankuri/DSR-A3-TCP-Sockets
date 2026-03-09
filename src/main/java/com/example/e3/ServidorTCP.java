package com.example.e3;

import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

class ServidorTCP {

    // Configuración del servidor
    // private static final String _IP = "25.89.100.43";
    private static final String _IP = "192.168.1.67";

    private static final int _PUERTO = 1234;
    private static final int BACKLOG = 50;

    public static void main(String args[]) throws UnknownHostException {

        InetAddress ip = InetAddress.getByName(_IP);

        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        try {

            System.out.println("IP de LocalHost = " + InetAddress.getLocalHost());

            System.out.println("\nEscuchando en:");
            System.out.println("IP Host = " + ip.getHostAddress());
            System.out.println("Puerto = " + _PUERTO);

        } catch (UnknownHostException uhe) {
            System.err.println("No puedo saber la dirección IP local: " + uhe);
        }

        ServerSocket serverSocket = null;

        try {

            // serverSocket = new ServerSocket(_PUERTO); // si se usa localhost
            serverSocket = new ServerSocket(_PUERTO, BACKLOG, ip);

        } catch (IOException ioe) {
            System.err.println("Error al abrir el socket de servidor: " + ioe);
            System.exit(-1);
        }

        int entrada;
        long salida;

        while (true) {

            try {

                // Esperamos conexión
                Socket socketPeticion = serverSocket.accept();

                DataInputStream datosEntrada =
                        new DataInputStream(socketPeticion.getInputStream());

                DataOutputStream datosSalida =
                        new DataOutputStream(socketPeticion.getOutputStream());

                int puertoRemitente = socketPeticion.getPort();
                InetAddress ipRemitente = socketPeticion.getInetAddress();

                // Leemos el número enviado
                entrada = datosEntrada.readInt();

                // Calculamos el cuadrado
                salida = (long) entrada * (long) entrada;

                // Enviamos resultado
                datosSalida.writeLong(salida);

                datosEntrada.close();
                datosSalida.close();
                socketPeticion.close();

                System.out.println(
                        formatter.format(new Date()) +
                        " Cliente = " + ipRemitente + ":" + puertoRemitente +
                        "\tEntrada = " + entrada +
                        "\tSalida = " + salida
                );

            } catch (Exception e) {
                System.err.println("Se ha producido la excepción: " + e);
            }
        }
    }
}