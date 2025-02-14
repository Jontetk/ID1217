package HangryBirds;
public class Dish {
    private Worm[] wormArray;
    private final int capacity;
    private int index;
    
    public Dish(int capacity) {
        this.wormArray = new Worm[capacity];
        for (Worm worm:wormArray){
            worm = new Worm();
        }
        this.capacity = capacity;
        this.index = capacity-1;
    }

    public int getCapacity(){
        return this.capacity;
    }

    public boolean isEmpty(){
        return this.index < 0;
    }


    public Worm take() {
        Worm currWorm = wormArray[index];
        wormArray[index--] = null;
        return currWorm;    
    }



    /**
     * Called dish empty to fill with new dishes.
     */
    public void fill() {
        for (Worm worm:wormArray){
            worm = new Worm();
        }
        this.index = capacity-1;
    }
    

}
