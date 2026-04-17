package com.rfid.entity;

public class TagDTO {
    private String deviceId;
    private String epc;
    private int rssi;
    private String readerId;
    private String antennaId;
    private double frequency;
    private double phase;
    private long timestamp;

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getEpc() { return epc; }
    public void setEpc(String epc) { this.epc = epc; }

    public int getRssi() { return rssi; }
    public void setRssi(int rssi) { this.rssi = rssi; }

    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }

    public String getAntennaId() { return antennaId; }
    public void setAntennaId(String antennaId) { this.antennaId = antennaId; }

    public double getFrequency() { return frequency; }
    public void setFrequency(double frequency) { this.frequency = frequency; }

    public double getPhase() { return phase; }
    public void setPhase(double phase) { this.phase = phase; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
