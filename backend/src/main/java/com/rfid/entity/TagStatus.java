package com.rfid.entity;

public class TagStatus {

    private String epc;
    private String deviceId;
    private int rssi;
    private long lastSeen;
    private double estimatedX;
    private double estimatedY;
    private String locationLabel;
    private String[] recentDevices;
    private String taskState;
    private String taskMessage;

    public String getEpc() {
        return epc;
    }

    public void setEpc(String epc) {
        this.epc = epc;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public int getRssi() {
        return rssi;
    }

    public void setRssi(int rssi) {
        this.rssi = rssi;
    }

    public long getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }

    public double getEstimatedX() {
        return estimatedX;
    }

    public void setEstimatedX(double estimatedX) {
        this.estimatedX = estimatedX;
    }

    public double getEstimatedY() {
        return estimatedY;
    }

    public void setEstimatedY(double estimatedY) {
        this.estimatedY = estimatedY;
    }

    public String getLocationLabel() {
        return locationLabel;
    }

    public void setLocationLabel(String locationLabel) {
        this.locationLabel = locationLabel;
    }

    public String[] getRecentDevices() {
        return recentDevices;
    }

    public void setRecentDevices(String[] recentDevices) {
        this.recentDevices = recentDevices;
    }

    public String getTaskState() {
        return taskState;
    }

    public void setTaskState(String taskState) {
        this.taskState = taskState;
    }

    public String getTaskMessage() {
        return taskMessage;
    }

    public void setTaskMessage(String taskMessage) {
        this.taskMessage = taskMessage;
    }
}
