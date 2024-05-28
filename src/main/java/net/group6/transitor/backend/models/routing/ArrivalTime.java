package net.group6.transitor.backend.models.routing;

public class ArrivalTime {
    private int time;
    private Connection connection;

    public ArrivalTime(int time) {
        this.time = time;
        this.connection = null;
    }

    public ArrivalTime(int time, Connection connection) {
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

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }
}
