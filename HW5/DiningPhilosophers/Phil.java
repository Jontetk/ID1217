package DiningPhilosophers;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Random;

public class Phil extends Thread{
    private int index;

    private int leftFork; 
    private int rightFork; 

    private int port;
    private InetAddress address;
    private Random random;
/**
 * 
 * @param index
 * @param leftFork
 * @param rightFork
 * @param port
 * @param hostname
 */
    public Phil(int index, int leftFork, int rightFork, int port, String hostname) {
        this.index = index;
        this.rightFork = rightFork;
        this.leftFork = leftFork;
        this.port = port;
        this.random = new Random();
        
        try{
            this.address = InetAddress.getByName(hostname);
        } catch (UnknownHostException e) {
            System.err.println(e);
        }
    }


    public void run() {
        try {

     
                

            sleep(500);
            Socket socket = new Socket(address, port);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream());
            while (true) {
            sleep(random.nextInt(500,5000));
            // do request both forks
                boolean successful;
                do {
                    sleep(10); // wait before next request
                    
                    
                    output.writeInt(leftFork);
                    output.writeInt(rightFork);
                    output.writeInt(index);
                    output.writeBoolean(true); // indicates want to take

                    
                    successful = input.readBoolean(); // true if got forks otherwise false
                    // System.out.println("CLIENT: philosopher: "+index+" requested forks, success="+successful);
                } while (!successful);

                
                System.out.println("CLIENT: philosopher: "+index+" ate");
                // return the back forks
                sleep(random.nextInt(200,2000));
                output.writeInt(leftFork);
                output.writeInt(rightFork);
                output.writeInt(index);
                output.writeBoolean(false); 
                System.out.println("CLIENT: philosopher: "+index+" gave back forks");
        }
        
            
        } catch (Exception e) {
            System.err.println(e);
        }
        


    }

}
