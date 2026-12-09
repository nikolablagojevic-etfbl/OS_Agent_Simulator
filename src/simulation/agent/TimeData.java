package src.simulation.agent;

public class TimeData {
    private int entryTime;
    private int startTime;
    private int endTime;
    private int blockedTime;
    private int waitingTime;

    public int getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(int entryTime) {
        this.entryTime = entryTime;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public int getBlockedTime() {
        return blockedTime;
    }

    public void setBlockedTime(int blockedTime) {
        this.blockedTime = blockedTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public void setWaitingTime(int waitingTime) {
        this.waitingTime = waitingTime;
    }

    public TimeData(int entryTime, int startTime, int endTime, int downTime, int waitingTime) {
        this.entryTime = entryTime;
        this.startTime = startTime;
        this.endTime = endTime;
        this.blockedTime = downTime;
        this.waitingTime = waitingTime;
    }

    public TimeData(int entryTime) {
        this.entryTime = entryTime;
        this.blockedTime = this.waitingTime = 0;
        this.startTime = this.endTime = -1;
    }
}
