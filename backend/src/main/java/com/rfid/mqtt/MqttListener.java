package com.rfid.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rfid.config.MqttProperties;
import com.rfid.entity.TagDTO;
import com.rfid.service.RfidService;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class MqttListener implements MqttCallbackExtended {

    private static final Logger logger = LoggerFactory.getLogger(MqttListener.class);

    private final MqttClient client;
    private final ObjectMapper objectMapper;
    private final RfidService rfidService;
    private final MqttProperties mqttProperties;

    public MqttListener(@Qualifier("mqttSubscriber") MqttClient client,
                        ObjectMapper objectMapper,
                        RfidService rfidService,
                        MqttProperties mqttProperties) {
        this.client = client;
        this.objectMapper = objectMapper;
        this.rfidService = rfidService;
        this.mqttProperties = mqttProperties;
    }

    @PostConstruct
    public void subscribe() {
        try {
            client.setCallback(this);
            client.subscribe(mqttProperties.getDataTopic(), mqttProperties.getSubscribeQos());
            logger.info("subscribed to MQTT topic {}", mqttProperties.getDataTopic());
        } catch (MqttException e) {
            throw new IllegalStateException("Unable to subscribe to MQTT topic", e);
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        logger.warn("MQTT connection lost", cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        try {
            TagDTO tag = objectMapper.readValue(message.getPayload(), TagDTO.class);
            rfidService.handle(tag);
        } catch (Exception e) {
            logger.error("failed to process MQTT message from {}", topic, e);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // no-op
    }

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        if (!reconnect) {
            return;
        }
        try {
            client.subscribe(mqttProperties.getDataTopic(), mqttProperties.getSubscribeQos());
            logger.info("re-subscribed to {}", mqttProperties.getDataTopic());
        } catch (MqttException e) {
            logger.error("failed to re-subscribe after reconnect", e);
        }
    }
}
