package vitalitus.hw3;

import java.net.*;
import java.io.IOException;
import java.util.Random;

public class StoreClientUDP {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 8082;
    private static final int TIMEOUT = 2000;
    private static final int MAX_RETRIES = 3;

    public static void main(String[] args) {
        System.out.println("--- Запуск UDP Клієнта ---");
        Random random = new Random();

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(TIMEOUT);
            InetAddress serverAddress = InetAddress.getByName(SERVER_IP);

            for (int i = 0; i < 5; i++) {
                String msg = "ADD_QTY,Гречка," + (random.nextInt(10) + 1);
                byte[] sendData = msg.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, PORT);

                boolean success = false;
                int retries = 0;

                while (!success && retries < MAX_RETRIES) {
                    try {
                        System.out.println("[Клієнт] Відправка пакету (спроба " + (retries + 1) + "): " + msg);
                        socket.send(sendPacket);

                        byte[] receiveData = new byte[1024];
                        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                        socket.receive(receivePacket);

                        String response = new String(receivePacket.getData(), 0, receivePacket.getLength());
                        System.out.println("[Клієнт] Отримано відповідь: " + response);
                        success = true;

                    } catch (SocketTimeoutException e) {
                        retries++;
                        System.err.println("[Клієнт] Пакет втрачено (таймаут). Повторна відправка...");
                    }
                }

                if (!success) {
                    System.out.println("[Клієнт] Не вдалося доставити пакет після " + MAX_RETRIES + " спроб.");
                }
                Thread.sleep(1500);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
