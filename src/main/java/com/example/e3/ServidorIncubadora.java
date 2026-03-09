package com.example.e3;

import java.io.*;
import java.net.*;
import java.time.LocalDateTime;

public class ServidorIncubadora {

    private static final int PUERTO = 5000;

    public static void main(String[] args) {
        System.out.println("Servidor de Incubadora iniciado...");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            while (true) {
                Socket cliente = servidor.accept();
                new Thread(new ManejadorCliente(cliente)).start();
            }

        } catch (IOException e) {
            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }
}

class ManejadorCliente implements Runnable {

    private Socket socket;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try (
            BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(
                socket.getOutputStream(), true)
        ) {

            String datos = entrada.readLine();
            String ip = socket.getInetAddress().getHostAddress();

            // Separar datos recibidos
            String[] partes = datos.split(";");
            int temperatura = Integer.parseInt(partes[0].split(":")[1]);
            int humedad = Integer.parseInt(partes[1].split(":")[1]);

            // Evaluar estados
            String estadoTemp = evaluarTemperatura(temperatura);
            String estadoHum = evaluarHumedad(humedad);

            String resultado =
                (estadoTemp.equals("NORMAL") && estadoHum.equals("NORMAL"))
                ? "ESTABLE" : "ALERTA";

            // Registro en consola
            System.out.println("--------------------------------------------------");
            System.out.println("IP Cliente: " + ip);
            System.out.println("Fecha/Hora: " + LocalDateTime.now());
            System.out.println("Temperatura: " + temperatura + " → " + estadoTemp);
            System.out.println("Humedad: " + humedad + " → " + estadoHum);
            System.out.println("Resultado: " + resultado);

            // Respuesta al cliente
            String respuesta = "TEMP=" + estadoTemp +
                               ";HUM=" + estadoHum +
                               ";RESULTADO=" + resultado;

            salida.println(respuesta);

        } catch (Exception e) {
            System.out.println("Error con cliente: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error al cerrar socket.");
            }
        }
    }

    private String evaluarTemperatura(int t) {
        if (t < 36) return "BAJA";
        if (t <= 38) return "NORMAL";
        return "ALTA";
    }

    private String evaluarHumedad(int h) {
        if (h < 50) return "BAJA";
        if (h <= 70) return "NORMAL";
        return "ALTA";
    }
}