package vitalitus.hw; // перевірте, щоб пакет збігався з вашим

import java.util.concurrent.BlockingQueue;

public class Processor implements Runnable {
    private final BlockingQueue<Message> inQueue;
    private final BlockingQueue<Message> outQueue;
    private final Warehouse warehouse;
    private volatile boolean running = true;

    public Processor(BlockingQueue<Message> inQueue, BlockingQueue<Message> outQueue, Warehouse warehouse) {
        this.inQueue = inQueue;
        this.outQueue = outQueue;
        this.warehouse = warehouse;
    }

    public void process(Message msg) throws InterruptedException {
        if (msg.type == CommandType.ADD_QTY) {
            warehouse.addQuantity(msg.productName, msg.quantity);
            msg.responseStatus = "OK. Додано. Залишок " + msg.productName + ": " + warehouse.getQuantity(msg.productName);

        } else if (msg.type == CommandType.SUB_QTY) {
            warehouse.subQuantity(msg.productName, msg.quantity);
            msg.responseStatus = "OK. Списано. Залишок " + msg.productName + ": " + warehouse.getQuantity(msg.productName);

        } else if (msg.type == CommandType.GET_QTY) {
            msg.responseStatus = "OK. Поточний залишок " + msg.productName + ": " + warehouse.getQuantity(msg.productName);

        } else {
            msg.responseStatus = "ERROR. Команда ще не реалізована";
        }
        outQueue.put(msg);
    }

    @Override
    public void run() {
        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                Message msg = inQueue.take();
                process(msg);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void stop() {
        running = false;
    }
}