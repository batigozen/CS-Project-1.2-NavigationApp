package net.group6.transitor.backend.models.bus;

public class Transfer {
    private Integer fromStopId;
    private Integer toStopId;
    private Integer fromRouteId;
    private Integer toRouteId;
    private Integer fromTripId;
    private Integer toTripId;
    private Integer transferType;
    private Integer minTransferTime;

    public Transfer(Integer fromStopId, Integer toStopId, Integer fromRouteId, Integer toRouteId, Integer fromTripId,
            Integer toTripId,
            Integer transferType, Integer minTransferTime) {
        this.fromStopId = fromStopId;
        this.toStopId = toStopId;
        this.fromRouteId = fromRouteId;
        this.toRouteId = toRouteId;
        this.fromTripId = fromTripId;
        this.toTripId = toTripId;
        this.transferType = transferType;
        this.minTransferTime = minTransferTime;
    }

    // Getters and setters
    public Integer getFromStopId() {
        return fromStopId;
    }

    public void setFromStopId(Integer fromStopId) {
        this.fromStopId = fromStopId;
    }

    public Integer getToStopId() {
        return toStopId;
    }

    public void setToStopId(Integer toStopId) {
        this.toStopId = toStopId;
    }

    public Integer getFromRouteId() {
        return fromRouteId;
    }

    public void setFromRouteId(Integer fromRouteId) {
        this.fromRouteId = fromRouteId;
    }

    public Integer getToRouteId() {
        return toRouteId;
    }

    public void setToRouteId(Integer toRouteId) {
        this.toRouteId = toRouteId;
    }

    public Integer getFromTripId() {
        return fromTripId;
    }

    public void setFromTripId(Integer fromTripId) {
        this.fromTripId = fromTripId;
    }

    public Integer getToTripId() {
        return toTripId;
    }

    public void setToTripId(Integer toTripId) {
        this.toTripId = toTripId;
    }

    public Integer getTransferType() {
        return transferType;
    }

    public void setTransferType(Integer transferType) {
        this.transferType = transferType;
    }

    public Integer getMinTransferTime() {
        return minTransferTime;
    }

    public void setMinTransferTime(Integer minTransferTime) {
        this.minTransferTime = minTransferTime;
    }

    @Override
    public String toString() {
        return "Transfer{" +
                "fromStopId=" + fromStopId +
                ", toStopId=" + toStopId +
                ", fromRouteId=" + fromRouteId +
                ", toRouteId=" + toRouteId +
                ", fromTripId=" + fromTripId +
                ", toTripId=" + toTripId +
                ", transferType=" + transferType +
                ", minTransferTime=" + minTransferTime +
                '}';
    }
}
