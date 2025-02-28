public class Main {


    /**
     * Philosophers try requesting for both forks, by sending the index of the forks it wants.
     * server responds by permitting the request (return true) only if both forks are availible
     * otherwise false is sent which makes the phil wait a tiny amount and then try to acquire the forks again
     * 
     * a bool value is sent by philosophers used to determine if the forks are to be taken or returned 
     *
     * The forks are free if they are marked as -1 and taken if they have an index of a philospher
     * 
     * 
     * 
     *  
     */



    public static void main(String[] args) {
        int philCount = 5;
        int forks[] = new int[philCount];
        Phil phils[] = new Phil[philCount];
        for (int i = 0; i<philCount;i++ ) {
            forks[i] = -1;
        }
        Server server = new Server(4096, forks);
        //server.start();

        for (int i = 0; i<philCount;i++) {
            phils[i] = new Phil(i, i, (i+1) % philCount, 4096, "localhost");
        }

        for (int i = 0; i<philCount;i++ ){
            phils[i].start();
        }


        



    }
}