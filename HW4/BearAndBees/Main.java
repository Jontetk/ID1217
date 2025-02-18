package BearAndBees;

import java.util.concurrent.Semaphore;

public class Main {
    static final int beeCount = 10;
    static final int capacity = 20;
    public static void main(String[] args) {
        Semaphore potFull = new Semaphore(0);
        Semaphore potLock = new Semaphore(1,true);
        Semaphore potEmpty = new Semaphore(capacity);

        HoneyPot pot = new HoneyPot(capacity);
       
        Bear bear = new Bear(pot, potFull, potEmpty, potLock);
        bear.start();
        Bee[] beesArr = new Bee[beeCount];
        int beeNum = 0;
        for(Bee bee:beesArr){
            bee = new Bee(beeNum++, pot, potFull,potEmpty,potLock);
            bee.start();
        }

    }
    
}