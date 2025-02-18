package HangryBirds;
import java.util.Random;




public class ParentBird extends Thread {
    private Dish dish;

    
    public ParentBird(Dish dish) {
        this.dish = dish;

    }
    

    // Gather food, then wait until waken up
    @Override
    public void run() {
        try {
            while(true) {
           
            dish.fill(); 
            System.out.println("GOT WORMS");

            }
        } catch (Exception e) {
            System.out.println(e);
        }
            
    }

}
