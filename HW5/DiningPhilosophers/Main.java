package DiningPhilosophers;
public class Main {

    public static void main(String[] args) {
        int philCount = 5;
        int forks[] = new int[philCount];
        Phil phils[] = new Phil[philCount];
        Server server = new Server(4096, forks);
        server.start();
        for (int i = 0; i<philCount;i++) {
            phils[i] = new Phil(i, i, (i+1) % philCount, 4096, null);
        }

        for (int i = 0; i<philCount;i++ ) {
            forks[i] = -1;
        }
        for (int i = 0; i<philCount;i++ ){
            phils[i].start();
        }



        



    }
}