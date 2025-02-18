package HangryBirds;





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
