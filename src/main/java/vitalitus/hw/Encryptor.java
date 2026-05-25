package vitalitus.hw;

import java.util.concurrent.BlockingQueue;

class Encryptor implements Runnable {
    private final BlockingQueue<Message> inQueue;
    private final BlockingQueue<byte[]> outQueue;
    private volatile boolean running = true;

    public Encryptor(BlockingQueue<Message> inQueue, BlockingQueue<byte[]> outQueue) {
        this.inQueue = inQueue; this.outQueue = outQueue;
    }

    public void encrypt(Message msg) throws InterruptedException {
        String response = msg.responseStatus;
        outQueue.put(response.getBytes());
    }

    @Override
    public void run() {
        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                Message msg = inQueue.take();
                encrypt(msg);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public void stop() { running = false; }
}
