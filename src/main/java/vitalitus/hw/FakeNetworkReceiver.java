package vitalitus.hw;

import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class FakeNetworkReceiver implements NetworkReceiver, Runnable {
    private final BlockingQueue<byte[]> outQueue;
    private volatile boolean running = true;
    private final Random random = new Random();

    public FakeNetworkReceiver(BlockingQueue<byte[]> outQueue) {
        this.outQueue = outQueue;
    }

    @Override
    public void receiveMessage() {
        try {
            String[] commands = {"ADD_QTY", "SUB_QTY", "GET_QTY"};
            String randomCommand = commands[random.nextInt(commands.length)];
            String fakeData = randomCommand + ",Гречка," + (random.nextInt(20) + 1);

            outQueue.put(fakeData.getBytes());
            System.out.println("[Receiver] Мережа імітувала пакет: " + fakeData);
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            receiveMessage();
        }
    }

    public void stop() {
        this.running = false;
    }
}
