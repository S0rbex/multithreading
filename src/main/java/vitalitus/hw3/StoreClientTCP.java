package vitalitus.hw3;

import java.io.*;
import java.net.Socket;
import java.util.Random;

public class StoreClientTCP {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 8081;

    public static void main(String[] args) {
        System.out.println("--- Запуск TCP Клієнта ---");
        Random random = new Random();
        String[] commands = {"ADD_QTY", "SUB_QTY", "GET_QTY"};

        while (true) {
            try (Socket socket = new Socket(SERVER_IP, PORT);
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                System.out.println("[Клієнт] З'єднання з сервером встановлено!");

                while (true) {
                    String cmd = commands[random.nextInt(commands.length)];
                    String msg = cmd + ",Гречка," + (random.nextInt(20) + 1);

                    out.println(msg);

                    String response = in.readLine();
                    if (response == null) {
                        throw new IOException("Сервер розірвав з'єднання");
                    }

                    System.out.println("[Клієнт] Отримано від сервера: " + response);
                    Thread.sleep(2000);
                }

            } catch (IOException | InterruptedException e) {
                System.err.println("[Клієнт] Помилка зв'язку: Сервер недоступний (" + e.getMessage() + ")");
                System.out.println("[Клієнт] Спроба відновлення з'єднання через 3 секунди...");
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}
