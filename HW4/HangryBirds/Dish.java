package HangryBirds;

import java.util.concurrent.CyclicBarrier;

public class Dish {
    private Worm[] wormArray;
    private final int capacity;
    private int index;
    private Object dishEmpty = new Object();
    private Object birdWait = new Object();
    private CyclicBarrier barrier = new CyclicBarrier(2);

    public Dish(int capacity) {
        this.wormArray = new Worm[capacity];
        for (Worm worm : wormArray) {
            worm = new Worm();
        }
        this.capacity = capacity;
        this.index = capacity - 1;
    }

    public int getCapacity() {
        return this.capacity;
    }

    public synchronized boolean isEmpty() {
        return this.index < 0;
    }




    public Worm take(int birdNumber,int eatenTimes) throws Exception {
        Worm currWorm;

        synchronized (birdWait) {

            if (this.isEmpty()) {
                barrier.await(); // ensures the parent ready before getting signal
                synchronized (dishEmpty) {
                    dishEmpty.notify();
                }
                    System.out.println("Bird: " + String.valueOf(birdNumber) + " found empty plate and chirped");
                    barrier.await(); // gets signalled so that it can keep eating
     
            }
        }
        synchronized(this) {
            currWorm = wormArray[index];
            wormArray[index--] = null;
            System.out.println("Bird: "+ String.valueOf(birdNumber) + " has eaten a worm, it has eaten " + String.valueOf(eatenTimes)); // debug print
        }
        return currWorm;

    }

    public void fill() throws Exception {


        synchronized(dishEmpty) {
            barrier.await(); // ensures the parent ready before getting signal
            dishEmpty.wait();
        }
           
            synchronized(this) {
            for (Worm worm : wormArray) {
                worm = new Worm();
            }
            this.index = capacity - 1;
            System.out.println("GOT WORMS");
            barrier.await(); // Signal to bird that it can keep eating
            }
        }


    }


