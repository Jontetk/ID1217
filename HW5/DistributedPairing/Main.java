package DistributedPairing;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) throws Exception{
        int studentAmount = 16;
        Teacher teacher = new Teacher(4096, 2, studentAmount);
        teacher.start();
        Student[] students = new Student[studentAmount];
        for (int i = 0; i<studentAmount;i++) {
            students[i] = new Student(i, 4096, "localhost");
        }
        for (int i = 0; i<studentAmount;i++) {
            students[i].start();
        }

        for(int i = 0; i<studentAmount;i++) {
            students[i].join();
        }
        ArrayList<Student> printedStudet = new ArrayList<Student>();
        for(Student student:students) {
            if (!printedStudet.contains(student) && student.getMember()>=0) {
                System.out.println("Student: "+student.getIndex() +" has partner: "+ student.getMember()+ " ");
                System.out.println("Student: "+students[student.getMember()].getIndex() +" has partner: "+ students[student.getMember()].getMember()+ " ");
                printedStudet.add(student);
                printedStudet.add(students[student.getMember()]);
            }
            else if(student.getMember()<0){
                System.out.println("Student: "+student.getIndex()+ " was alone :(");
            }
            
        }
    }
}