package DistributedPairing;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class Student extends Thread {
    private int index;
    private int member = 0; // this students project partner/member
    private int port;
    private InetAddress address;

    /**
     * 
     * @param index
     * @param port     the port that student (client) connects to
     * @param hostname
     */
    public Student(int index, int port, String hostname) {
        try {
            this.index = index;
            this.address = InetAddress.getByName(hostname);
            this.port = port;
        } catch (UnknownHostException e) {
            System.err.println(e);
        }

    }

    public void run() {
        try {
            sleep(500);
            Socket socket = new Socket(address, port);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            output.writeInt(index);
            DataInputStream input = new DataInputStream(socket.getInputStream());
            member = input.readInt();
            socket.close();
            


        } catch (Exception e) {
            System.err.println(e);
        }

    }

    public int getIndex() {
        return index;
    }

    public int getMember() {
        return member;
    }
}