package BearAndBees;

import java.util.concurrent.CyclicBarrier;

public class HoneyPot {
    private int honey;
    private final int capacity;

    private CyclicBarrier barrier = new CyclicBarrier(2);
    private Object beeWait = new Object();
    private Object potFull = new Object();

    public HoneyPot(int capacity) {
        this.honey = 0;
        this.capacity = capacity;
    }

    public void putHoney(int number, int putCount) throws Exception {
    synchronized (beeWait) {    
        synchronized (this) {
            this.honey++;
            System.out.println("Bee: " + String.valueOf(number) + " put honey again, it has put honey "
                    + String.valueOf(putCount++) + " times" +", HoneyAmnt:"+ String.valueOf(this.honey));
        }
            if (isFull()) {
                barrier.await();
                synchronized (potFull) {
                    potFull.notifyAll();
                    System.out
                            .println("Bee: " + String.valueOf(number) + " filled the pot to the max and woke the bear");
                    
                }
                barrier.await();
            }
        }
    }

    public void eatHoney() throws Exception {
        synchronized (potFull) {
            barrier.await();
            potFull.wait();
        }
            synchronized (this) {
                this.honey = 0;
                System.out.println("Bear ate");

            barrier.await();
        }
    }

    public synchronized boolean isFull() {
        return this.honey == this.capacity;
    }

    public int getCapacity() {
        return this.capacity;
    }

}
