package HangryBirds;



// Solution is not fair as there is no guarantee for
// lack of starvation for any slower threads
// the monitors do not do fair ordering for request handling, 
// Theoretically a super quick thread making ton of requests can hog all runtime

public class Main {

    static final int birdCount = 10;
    static final int wormCount = 5;
    public static void main(String[] args) throws Exception{
        Dish dish = new Dish(wormCount);
        BabyBird[] babys = new BabyBird[birdCount];
        ParentBird parent = new ParentBird(dish);
        parent.start();
        int num = 0;
        for (BabyBird bird:babys) {
            bird = new BabyBird(num, dish);
            bird.start();
            num++;
        }
        

        

    }



}
