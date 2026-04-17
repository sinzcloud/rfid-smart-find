package com.rfid.service;

import com.rfid.config.MqttProperties;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class MqttService {

    private static final Logger logger = LoggerFactory.getLogger(MqttService.class);

    private final MqttClient client;
    private final MqttProperties mqttProperties;

    public MqttService(@Qualifier("mqttPublisher") MqttClient client, MqttProperties mqttProperties) {
        this.client = client;
        this.mqttProperties = mqttProperties;
    }

    public void publish(String topic, String payload) {
        try {
            MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
            message.setQos(mqttProperties.getPublishQos());
            message.setRetained(false);
            client.publish(topic, message);
        } catch (MqttException e) {
            logger.error("Failed to publish MQTT message to {}", topic, e);
            throw new IllegalStateException("Unable to publish MQTT message", e);
        }
    }
}
