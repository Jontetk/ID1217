package HangryBirds;
public class Dish {
    private Worm[] wormArray;
    private int count;
    private int index;
    
    public Dish(int count) {
        this.wormArray = new Worm[count];
        for (Worm worm:wormArray){
            worm = new Worm();
        }
        this.count = count;
        this.index = count-1;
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
        this.index = count-1;
    }
    

}
