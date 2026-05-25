package vitalitus.hw;

import java.util.concurrent.BlockingQueue;

class Decryptor implements Runnable {
    private final BlockingQueue<byte[]> inQueue;
    private final BlockingQueue<Message> outQueue;
    private volatile boolean running = true;

    public Decryptor(BlockingQueue<byte[]> inQueue, BlockingQueue<Message> outQueue) {
        this.inQueue = inQueue; this.outQueue = outQueue;
    }

    public void decript(byte[] data) throws InterruptedException {
        String raw = new String(data);
        String[] parts = raw.split(",");
        Message msg = new Message(CommandType.valueOf(parts[0]), parts[1], Integer.parseInt(parts[2]));
        outQueue.put(msg);
    }

    @Override
    public void run() {
        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                byte[] data = inQueue.take();
                decript(data);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public void stop() { running = false; }
}
