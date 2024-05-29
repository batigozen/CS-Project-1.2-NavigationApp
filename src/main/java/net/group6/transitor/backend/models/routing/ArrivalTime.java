package net.group6.transitor.backend.models.routing;

public class ArrivalTime {
    private int time;
    private BusConnection connection;

    public ArrivalTime(int time) {
        this.time = time;
        this.connection = null;
    }

    public ArrivalTime(int time, BusConnection connection) {
        this.time = time;
        this.connection = connection;
    }

    // Getters and setters
    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public BusConnection getConnection() {
        return connection;
    }

    public void setConnection(BusConnection connection) {
        this.connection = connection;
    }

    @Override
    public String toString() {
        return "ArrivalTime{" +
                "time=" + time +
                ", connection=" + connection +
                '}';
    }
}
