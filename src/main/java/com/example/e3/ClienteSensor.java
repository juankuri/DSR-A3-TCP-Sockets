package com.example.e3;
        
import java.io.*;
import java.net.*;
import java.util.Random;

public class ClienteSensor {

    private static final String HOST = "192.168.1.71";
    private static final int PUERTO = 5000;

    public static void main(String[] args) {

        Random random = new Random();

        for (int i = 1; i <= 5; i++) {

            int temperatura = 34 + random.nextInt(10);
            int humedad = 45 + random.nextInt(35);

            try (
                Socket socket = new Socket(HOST, PUERTO);
                BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
                PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(), true)
            ) {

                String mensaje = "TEMP:" + temperatura +
                                 ";HUM:" + humedad;

                salida.println(mensaje);

                String respuesta = entrada.readLine();

                System.out.println("Envío #" + i);
                System.out.println("Datos enviados: " + mensaje);
                System.out.println("Respuesta servidor: " + respuesta);
                System.out.println("-------------------------------------");

                Thread.sleep(1000);

            } catch (Exception e) {
                System.out.println("Error en cliente: " + e.getMessage());
            }
        }
    }
}