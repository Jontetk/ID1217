package BearAndBees;

// Solution is not fair as there is no guarantee for
// lack of starvation for any slower threads
// the monitors do not do fair ordering for request handling, 
// Theoretically a super quick thread making ton of requests can hog all runtime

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