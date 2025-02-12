package HangryBirds;
import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.stream.LongStream;

public class BabyBird extends Thread{
    private int number; // for printing purpouses
    private Dish dish;
    private Semaphore dishEmpty;
    private Semaphore dishFull;
    private Semaphore dishLock;
    private Random random;

    private int eatenTimes;

    public BabyBird(int number, Dish dish, Semaphore dishEmpty, Semaphore dishFull, Semaphore dishLock) {
        this.number = number;
        this.dish = dish;
        this.dishEmpty = dishEmpty;
        this.dishFull = dishFull;
        this.dishLock = dishLock;
        this.random = new Random(number);

        this.eatenTimes = 0;
        
    }


    
    // TODO Discuss fairness. 
    // TODO implement new version Fair verison (maybe w a ticket system). 

    /**
     * What the thread does.
     * Each bird eat a worm, sleep, wake up parent when dish empty.
     */
    @Override
    public void run (){
        try {
            while(true) {
                dishFull.acquire();
                dishLock.acquire();
                dish.take();
                System.out.println("Bird: "+ String.valueOf(this.number) + " has eaten a worm, it has eaten " + String.valueOf(++this.eatenTimes)); // debug print
                dishEmpty.release(); 
                if (dish.isEmpty()) {
                    System.out.println("Bird: "+String.valueOf(this.number)+" ate the last food and chirped");
                }
                dishLock.release();
                if(this.number == 7){
                    sleep(random.nextLong(500,1000)); // let 7th bird be the early bird that gets the worm
                }
                else
                    sleep(random.nextLong(5000,10000));
            }
        }
        catch(Exception e) {
            System.out.println(e);
        }

        
    }
    





}
