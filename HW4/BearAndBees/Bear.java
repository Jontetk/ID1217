package BearAndBees;



public class Bear extends Thread{
    private HoneyPot pot;

    
    
    public Bear(HoneyPot pot) {
        this.pot = pot;

    }

    @Override
    public void run() {
        try {
            while (true) {

                pot.eatHoney();
            
            }
            
        } catch (Exception e) {
            System.out.println(e);
        }
    }


}
