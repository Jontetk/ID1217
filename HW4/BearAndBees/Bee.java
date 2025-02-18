package BearAndBees;

import java.util.Random;
import java.util.concurrent.Semaphore;

public class Bee extends Thread{
    private HoneyPot pot;
    private Semaphore potFull;
    private Semaphore potEmpty;
    private Semaphore potLock;
    private int number;
    private Random random;
    private int putCount; // for print purpouses count put honey count

    public Bee(int number, HoneyPot pot, Semaphore potFull, Semaphore potEmpty, Semaphore potLock) {
        this.pot = pot;
        this.potFull = potFull;
        this.potEmpty = potEmpty;
        this.potLock = potLock;
        this.number = number;
        this.putCount = 0;
        this.random = new Random(number);
    }

    @Override
    public void run() {
        try {
            while (true) {
                potEmpty.acquire();

                potLock.acquire();
                // CS for honeypot
                pot.putHoney();
                System.out.println("Bee: "+String.valueOf(number)+" put honey again, it has put honey "+String.valueOf(putCount++)+" times");
                potFull.release();
                if (pot.isFull()){
                    System.out.println("Bee: "+String.valueOf(number)+" filled the pot to the max and woke the bear");
                }
                potLock.release();
                sleep(random.nextLong(5000,10000));


            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    
}
