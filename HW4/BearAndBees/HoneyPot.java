package BearAndBees;



public class HoneyPot {
    private int honey;
    private final int capacity;
    
    public HoneyPot(int capacity) {
        this.honey = 0;
        this.capacity = capacity;
    }

    public void putHoney(){
        this.honey++;
    }
    
    public void eatHoney(){
        this.honey = 0;
    }

    public boolean isFull(){
        return this.honey == this.capacity;
    }

    public int getCapacity() {
        return this.capacity;
    }
    
}
