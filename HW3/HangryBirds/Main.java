package HangryBirds;
import java.util.concurrent.Semaphore;




public class Main {

    static final int birdCount = 10;
    static final int wormCount = 5;
    public static void main(String[] args) throws Exception{
        Semaphore dishFull = new Semaphore(wormCount);
        Semaphore dishLock = new Semaphore(1,true);
        Semaphore dishEmpty = new Semaphore(0); // initally parent sleep after gather
        
        Dish dish = new Dish(wormCount);
        BabyBird[] babys = new BabyBird[birdCount];
        ParentBird parent = new ParentBird(dish, dishEmpty, dishFull, dishLock,wormCount);
        parent.start();
        int num = 0;
        for (BabyBird bird:babys) {
            bird = new BabyBird(num, dish, dishEmpty, dishFull, dishLock);
            bird.start();
            num++;
        }
        
        

        

    }



}
