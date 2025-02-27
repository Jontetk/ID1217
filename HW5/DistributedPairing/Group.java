package DistributedPairing;

public class Group {
    private int[] group;
    private int groupIndex = 0;
    int size;

    public Group(int size) {
        this.size = size;
        this.group = new int[size];
    }

    public synchronized void addToGroup(int studentIndex) {
        if  (!groupFull()) {
            group[groupIndex++] = studentIndex;
        }
        else {
            throw new RuntimeException("Group is full");
        }
    }
    public synchronized boolean groupFull() {
        return this.groupIndex >= 2;
    }
    public synchronized void resetGroup() {
        this.group = new int[size];
        groupIndex = 0;
    }

    public int[] getGroup() {
        return group;
    }

    public void setGroup(int[] group) {
        this.group = group;
    }

    public int getGroupIndex() {
        return groupIndex;
    }

    public void setGroupIndex(int groupIndex) {
        this.groupIndex = groupIndex;
    }

}
