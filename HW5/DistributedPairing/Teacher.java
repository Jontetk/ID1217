package DistributedPairing;
import java.io.IOException;
import java.lang.Runnable;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.DataInputStream;
import java.io.DataOutputStream;
public class Teacher extends Thread {

    int port;
    int groupSize;
    AtomicInteger handledStudents;
    final int totalAmountOfStudents;
    CopyOnWriteArrayList<Group> groups;

    /**
     * 
     * @param port server port number
     * @param groupSize amount of concurrent connections / size of student group
     * @param totalAmountOfStudents total num of students in class 
     */
    public Teacher(int port, int groupSize,int totalAmountOfStudents) {
        this.port = port;
        this.groupSize = groupSize; 
        this.totalAmountOfStudents = totalAmountOfStudents; 
        this.handledStudents = new AtomicInteger(0);
        this.groups = new CopyOnWriteArrayList<Group>();
    }

    public void run() {
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(port);

            groups.add(new Group(groupSize));
            while (true) {
                
                Socket socket = serverSocket.accept();
                Handler handler = new Handler(socket);
                handler.setPriority(handler.getPriority()+1);
                handler.start();
                

            }

        } catch (IOException e) {
            System.err.println(e);
            return;
        }
    }

    /**
     * handles connections from studens
     */
    private class Handler extends Thread {
        private Socket socket;

        public Handler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                Group currentGroup;
                int studentIndex;
                // Create a new group if group is full
                synchronized(groups) {
                    currentGroup = groups.getLast();
                    if (groups.getLast().groupFull()) {
                        currentGroup = new Group(groupSize);
                        groups.add(currentGroup);
                    }
                    DataInputStream input = new DataInputStream(socket.getInputStream());
                    studentIndex = input.readInt();
                    currentGroup.addToGroup(studentIndex);
                    
                    handledStudents.incrementAndGet();
                    if(totalAmountOfStudents%2 == 1 && handledStudents.get() == totalAmountOfStudents) { 
                        DataOutputStream output = new DataOutputStream(socket.getOutputStream());
                        output.writeInt(studentIndex*-1); // last guy has no parnter so pair w own
                        socket.close();
                        return;
                    }
                    
                }
                // busy wait till group full
                while (!currentGroup.groupFull()){   
                    sleep(100);
                 }
                
                





                for(int memeber:currentGroup.getGroup()) {
                    if (memeber != studentIndex){
                        DataOutputStream output = new DataOutputStream(socket.getOutputStream());
                        output.writeInt(memeber);             
                        socket.close();
                        return;
                    }
                }
                
            
            }catch (Exception e) {
                System.err.println(e);
            }
        }
    }
}
