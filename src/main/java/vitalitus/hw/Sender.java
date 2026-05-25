package vitalitus.hw;

import java.util.concurrent.BlockingQueue;

class Sender implements Runnable {
    private final BlockingQueue<byte[]> inQueue;
    private volatile boolean running = true;

    public Sender(BlockingQueue<byte[]> inQueue) { this.inQueue = inQueue; }

    public void sendMessage(byte[] data) {
        System.out.println("[Sender] Відправлено клієнту: " + new String(data));
    }

    @Override
    public void run() {
        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                byte[] data = inQueue.take();
                sendMessage(data);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public void stop() { running = false; }
}
