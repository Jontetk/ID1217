package DiningPhilosophers;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;

import java.net.Socket;

public class Server extends Thread{

    private int port;
    private int[] forks; // shows if taken, values false by default, 

    public Server(int port, int[] forks) {
        this.port = port;
        this.forks = forks;
    }

    public void run() {
        try {
            
            ServerSocket serverSocket = null;
        
              
            
        
            serverSocket = new ServerSocket(port);

            while(true) {

                Socket socket = serverSocket.accept();
                Handler handler = new Handler(socket);
                handler.setPriority(handler.getPriority()+1);
                handler.start();
            }


        } catch (Exception e) {
            System.err.println(e);
        }
    }



    private class Handler extends Thread {
        private Socket socket;

        public Handler(Socket socket) {
            this.socket = socket;
        }
        public void run() {
            try {
                while (true) {
                
                        
                
                    DataInputStream input = new DataInputStream(socket.getInputStream());
                    DataOutputStream output = new DataOutputStream(socket.getOutputStream());

                    int leftFork = input.readInt();
                    int rightFork = input.readInt();
                    int philIndex = input.readInt();
                    if (input.readBoolean()) { // if client wants to to request
               
                        // System.out.println("SERVER: forks "+leftFork+" "+rightFork+ " were requested by philosopher: "+philIndex );

                        synchronized(forks) {
                            if(forks[leftFork] > -1 || forks[rightFork] > -1) { // check if either taken
                                output.writeBoolean(false);
                            }
                            else {
                                output.writeBoolean(true);
                                forks[leftFork] = philIndex;  //forks are taken
                                forks[rightFork] = philIndex;
                                System.out.println("SERVER: gave forks "+leftFork+" "+rightFork+ " to philosopher: "+philIndex );
                            }


                        }
                    }
                    else{
                       synchronized(forks) {
                            if(!(forks[leftFork] == philIndex && forks[rightFork] == philIndex)) {
                                throw new RuntimeException("Tried to return forks that were not taken by (themselves) philosopher: "+philIndex);
                            }

                            // free the forks
                            forks[leftFork] = -1;
                            forks[rightFork] = -1;
                            System.out.println("SERVER: took forks "+leftFork+" "+rightFork+ " from philosopher: "+philIndex );

                        }
                    }
                }

            } catch (Exception e) {
                System.err.println(e);
            }
        }


    }
}


// client writes its own philosopher_index when requesting forks
// when done writes -1 * philosopher_index to show you are done eating 