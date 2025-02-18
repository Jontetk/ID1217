package HangryBirds;
import java.util.Random;
import java.util.stream.LongStream;

public class BabyBird extends Thread{
    private int number; // for printing purpouses
    private Dish dish;
    private Random random;

    private int eatenTimes;

    public BabyBird(int number, Dish dish) {
        this.number = number;
        this.dish = dish;

        this.random = new Random(number);

        this.eatenTimes = 0;
        
    }


    


    @Override
    public void run (){
        try {
            while(true) {
                

                dish.take(number,++eatenTimes);
                

                sleep(random.nextLong(500,1000));
            }
        }
        catch(Exception e) {
            System.out.println(e);
        }

        
    }
    





}
