package vitalitus.hw3;

import vitalitus.hw.Warehouse;
import java.net.*;
import java.io.IOException;
import java.util.Random;

public class StoreServerUDP {
    private static final int PORT = 8082;
    private static final Warehouse warehouse = new Warehouse();

    public static void main(String[] args) {
        System.out.println("--- UDP Сервер запущено на порту " + PORT + " ---");
        Random random = new Random();

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] receiveData = new byte[1024];

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                socket.receive(receivePacket);

                String input = new String(receivePacket.getData(), 0, receivePacket.getLength());
                InetAddress clientIP = receivePacket.getAddress();
                int clientPort = receivePacket.getPort();

                System.out.println("\n[Сервер] Отримано: " + input + " від " + clientIP + ":" + clientPort);

                if (random.nextInt(100) < 20) {
                    System.out.println("[Сервер] СИМУЛЯЦІЯ: Пакет загубився у мережі. Ігноруємо.");
                    continue;
                }

                String[] parts = input.split(",");
                String response = "OK. Оброблено.";
                if (parts[0].equals("ADD_QTY")) {
                    warehouse.addQuantity(parts[1], Integer.parseInt(parts[2]));
                    response = "OK. UDP Додано. Залишок: " + warehouse.getQuantity(parts[1]);
                }

                byte[] sendData = response.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, clientIP, clientPort);
                socket.send(sendPacket);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
