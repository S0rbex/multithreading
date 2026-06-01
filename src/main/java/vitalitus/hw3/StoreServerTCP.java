package vitalitus.hw3;

import vitalitus.hw.CommandType;
import vitalitus.hw.Warehouse;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class StoreServerTCP {
    private static final int PORT = 8081;
    private static final Warehouse warehouse = new Warehouse();

    public static void main(String[] args) {
        System.out.println("--- TCP Сервер запущено на порту " + PORT + " ---");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[Сервер] Підключився новий клієнт: " + clientSocket.getInetAddress());

                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String input;
            while ((input = in.readLine()) != null) {
                System.out.println("[Сервер] Отримано запит: " + input);

                String[] parts = input.split(",");
                CommandType type = CommandType.valueOf(parts[0]);
                String product = parts[1];
                int qty = Integer.parseInt(parts[2]);

                String response = "";
                if (type == CommandType.ADD_QTY) {
                    warehouse.addQuantity(product, qty);
                    response = "OK. Додано. Залишок: " + warehouse.getQuantity(product);
                } else if (type == CommandType.SUB_QTY) {
                    warehouse.subQuantity(product, qty);
                    response = "OK. Списано. Залишок: " + warehouse.getQuantity(product);
                } else if (type == CommandType.GET_QTY) {
                    response = "OK. Поточний залишок: " + warehouse.getQuantity(product);
                }

                out.println(response);
            }
        } catch (IOException e) {
            System.out.println("[Сервер] Клієнт відключився.");
        }
    }
}
