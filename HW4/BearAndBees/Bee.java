package BearAndBees;

import java.util.Random;


public class Bee extends Thread{
    private HoneyPot pot;
   
    private int number;
    private Random random;
    private int putCount; // for print purpouses count put honey count

    public Bee(int number, HoneyPot pot) {
        this.pot = pot;
  
        this.number = number;
        this.putCount = 0;
        this.random = new Random(number);
    }

    @Override
    public void run() {
        try {
            while (true) {

                pot.putHoney(number, ++putCount);
    
                    

                sleep(random.nextLong(5000,10000));


            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    
}
