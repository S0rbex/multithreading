package vitalitus.hw;

import java.util.concurrent.*;

public class MainSecond {
    public static void main(String[] args) throws InterruptedException {
        Warehouse warehouse = new Warehouse();

        BlockingQueue<byte[]> rawMessages = new LinkedBlockingQueue<>();
        BlockingQueue<Message> decryptedMessages = new LinkedBlockingQueue<>();
        BlockingQueue<Message> processedMessages = new LinkedBlockingQueue<>();
        BlockingQueue<byte[]> responsesToSend = new LinkedBlockingQueue<>();

        ExecutorService receiversPool = Executors.newFixedThreadPool(2);
        ExecutorService decryptorsPool = Executors.newFixedThreadPool(2);
        ExecutorService processorsPool = Executors.newFixedThreadPool(4);
        ExecutorService encryptorsPool = Executors.newFixedThreadPool(3);
        ExecutorService sendersPool = Executors.newFixedThreadPool(5);

        System.out.println("--- Запуск сервера ---");

        FakeNetworkReceiver r = new FakeNetworkReceiver(rawMessages);
        for(int i = 0; i < 2; i++) {
            receiversPool.execute(r);
        }

        Decryptor d = new Decryptor(rawMessages, decryptedMessages);
        for(int i = 0; i < 2; i++) {
            decryptorsPool.execute(d);
        }

        Processor p = new Processor(decryptedMessages, processedMessages, warehouse);
        for(int i = 0; i < 4; i++) {
            processorsPool.execute(p);
        }

        Encryptor e = new Encryptor(processedMessages, responsesToSend);
        for(int i = 0; i < 3; i++) {
            encryptorsPool.execute(e);
        }

        Sender s = new Sender(responsesToSend);
        for(int i = 0; i < 5; i++) {
            sendersPool.execute(s);
        }
        Thread.sleep(5000);

        System.out.println("--- Зупинка сервера ---");
        r.stop(); d.stop(); p.stop(); e.stop(); s.stop();

        receiversPool.shutdownNow();
        decryptorsPool.shutdownNow();
        processorsPool.shutdownNow();
        encryptorsPool.shutdownNow();
        sendersPool.shutdownNow();
    }
}