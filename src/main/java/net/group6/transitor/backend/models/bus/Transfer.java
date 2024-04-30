package net.group6.transitor.backend.models.bus;

public class Transfer {
    private int fromStopId;
    private int toStopId;
    private int transferType;
    private int minTransferTime;

    public Transfer(int fromStopId, int toStopId, int transferType, int minTransferTime) {
        this.fromStopId = fromStopId;
        this.toStopId = toStopId;
        this.transferType = transferType;
        this.minTransferTime = minTransferTime;
    }

    // Getters and setters
    public int getFromStopId() {
        return fromStopId;
    }

    public void setFromStopId(int fromStopId) {
        this.fromStopId = fromStopId;
    }

    public int getToStopId() {
        return toStopId;
    }

    public void setToStopId(int toStopId) {
        this.toStopId = toStopId;
    }

    public int getTransferType() {
        return transferType;
    }

    public void setTransferType(int transferType) {
        this.transferType = transferType;
    }

    public int getMinTransferTime() {
        return minTransferTime;
    }

    public void setMinTransferTime(int minTransferTime) {
        this.minTransferTime = minTransferTime;
    }

    @Override
    public String toString() {
        return "Transfer{" +
                "fromStopId=" + fromStopId +
                ", toStopId=" + toStopId +
                ", transferType=" + transferType +
                ", minTransferTime=" + minTransferTime +
                '}';
    }
}