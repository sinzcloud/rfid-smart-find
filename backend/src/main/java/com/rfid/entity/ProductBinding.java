package com.rfid.entity;

public class ProductBinding {

    private String productCode;
    private String epc;
    private String stationId;
    private long updatedAt;

    public ProductBinding() {
    }

    public ProductBinding(String productCode, String epc, String stationId, long updatedAt) {
        this.productCode = productCode;
        this.epc = epc;
        this.stationId = stationId;
        this.updatedAt = updatedAt;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getEpc() {
        return epc;
    }

    public void setEpc(String epc) {
        this.epc = epc;
    }

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
