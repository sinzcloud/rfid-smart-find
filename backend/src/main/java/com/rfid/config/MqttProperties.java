package com.rfid.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mqtt")
public class MqttProperties {

    private String host = "localhost";
    private int port = 1883;
    private String username;
    private String password;
    private String publisherClientId = "rfid-backend-pub";
    private String subscriberClientId = "rfid-backend-sub";
    private String taskTopic = "rfid/task/001";
    private String dataTopic = "rfid/data/#";
    private String actuatorTopicPrefix = "rfid/actuators/";
    private int publishQos = 1;
    private int subscribeQos = 1;
    private int connectionTimeout = 10;
    private int keepAliveInterval = 60;
    private int maxInflight = 20;
    private boolean cleanSession = false;
    private String willTopic;
    private String willPayload = "{\"status\":\"offline\"}";

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }

    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPublisherClientId() { return publisherClientId; }
    public void setPublisherClientId(String publisherClientId) { this.publisherClientId = publisherClientId; }

    public String getSubscriberClientId() { return subscriberClientId; }
    public void setSubscriberClientId(String subscriberClientId) { this.subscriberClientId = subscriberClientId; }

    public String getTaskTopic() { return taskTopic; }
    public void setTaskTopic(String taskTopic) { this.taskTopic = taskTopic; }

    public String getDataTopic() { return dataTopic; }
    public void setDataTopic(String dataTopic) { this.dataTopic = dataTopic; }

    public String getActuatorTopicPrefix() { return actuatorTopicPrefix; }
    public void setActuatorTopicPrefix(String actuatorTopicPrefix) { this.actuatorTopicPrefix = actuatorTopicPrefix; }

    public int getPublishQos() {
        return publishQos;
    }

    public void setPublishQos(int publishQos) {
        this.publishQos = publishQos;
    }

    public int getSubscribeQos() {
        return subscribeQos;
    }

    public void setSubscribeQos(int subscribeQos) {
        this.subscribeQos = subscribeQos;
    }

    public int getConnectionTimeout() {
        return connectionTimeout;
    }

    public void setConnectionTimeout(int connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }

    public int getKeepAliveInterval() {
        return keepAliveInterval;
    }

    public void setKeepAliveInterval(int keepAliveInterval) {
        this.keepAliveInterval = keepAliveInterval;
    }

    public int getMaxInflight() {
        return maxInflight;
    }

    public void setMaxInflight(int maxInflight) {
        this.maxInflight = maxInflight;
    }

    public boolean isCleanSession() {
        return cleanSession;
    }

    public void setCleanSession(boolean cleanSession) {
        this.cleanSession = cleanSession;
    }

    public String getWillTopic() {
        return willTopic;
    }

    public void setWillTopic(String willTopic) {
        this.willTopic = willTopic;
    }

    public String getWillPayload() {
        return willPayload;
    }

    public void setWillPayload(String willPayload) {
        this.willPayload = willPayload;
    }
}
