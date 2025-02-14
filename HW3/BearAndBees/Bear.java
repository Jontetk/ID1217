package BearAndBees;

import java.util.concurrent.Semaphore;

public class Bear extends Thread{
    private HoneyPot pot;
    private Semaphore potFull;
    private Semaphore potEmpty;
    private Semaphore potLock;
    
    
    public Bear(HoneyPot pot, Semaphore potFull, Semaphore potEmpty, Semaphore potLock) {
        this.pot = pot;
        this.potFull = potFull;
        this.potEmpty = potEmpty;
        this.potLock = potLock;
    }

    @Override
    public void run() {
        try {
            while (true) {
                potFull.acquire(pot.getCapacity()); // sleep till pot full
                potLock.acquire();
                pot.eatHoney();
                System.out.println("Bear ate");
                potLock.release();
                potEmpty.release(pot.getCapacity());
            }
            
        } catch (Exception e) {
            System.out.println(e);
        }
    }


}
