package HangryBirds;
import java.util.Random;
import java.util.concurrent.Semaphore;



public class ParentBird extends Thread {
    private Dish dish;
    private Semaphore dishEmpty;
    private Semaphore dishFull;
    private Semaphore dishLock;
    private int wormCount;
    
    public ParentBird(Dish dish, Semaphore dishEmpty, Semaphore dishFull, Semaphore dishLock,int wormCount) {
        this.dish = dish;
        this.dishEmpty = dishEmpty;
        this.dishFull = dishFull;
        this.dishLock = dishLock;
        this.wormCount = wormCount;

    

    }
    

    // Gather food, then wait until waken up
    @Override
    public void run() {
        try {
            while(true) {
            dishEmpty.acquire(wormCount); // dish full so aquire lock to wait
            

           
            dishLock.acquire();
            dish.fill(); 
            System.out.println("GOT WORMS");
            dishLock.release();
            dishFull.release(wormCount); 
            }
        } catch (Exception e) {
            System.out.println(e);
        }
            
    }

}
