package BearAndBees;



public class Main {
    static final int beeCount = 20;
    static final int capacity = 10;
    public static void main(String[] args) {


        HoneyPot pot = new HoneyPot(capacity);
       
        Bear bear = new Bear(pot);
        bear.start();
        Bee[] beesArr = new Bee[beeCount];
        int beeNum = 0;
        for(Bee bee:beesArr){
            bee = new Bee(beeNum++, pot);
            bee.start();
        }

    }
    
}