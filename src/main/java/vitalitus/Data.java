package vitalitus;

public class Data {
    private int state = 1;

    public int getState() {
        return state;
    }

    public synchronized void Tic() {
        try {
            while (state != 1) {
                wait();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.print("Tic-");
        state = 2;
        notifyAll();
    }

    public synchronized void Tak() {
        try {
            while (state != 2) {
                wait();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.print("Tak-");
        state = 3;
        notifyAll();
    }

    public synchronized void Toy() {
        try {
            while (state != 3) {
                wait();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Toy");
        state = 1;
        notifyAll();
    }
}
