package com.rfid.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;

@Configuration
@EnableConfigurationProperties(MqttProperties.class)
public class MqttConfig {

    @Bean(name = "mqttPublisher")
    public MqttClient mqttPublisher(MqttProperties properties) throws MqttException {
        return createClient(properties, properties.getPublisherClientId());
    }

    @Bean(name = "mqttSubscriber")
    public MqttClient mqttSubscriber(MqttProperties properties) throws MqttException {
        return createClient(properties, properties.getSubscriberClientId());
    }

    private MqttClient createClient(MqttProperties properties, String clientId) throws MqttException {
        String serverUri = String.format("tcp://%s:%d", properties.getHost(), properties.getPort());
        MqttClient client = new MqttClient(serverUri, clientId, new MemoryPersistence());
        client.connect(buildOptions(properties));
        return client;
    }

    private MqttConnectOptions buildOptions(MqttProperties properties) {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(properties.isCleanSession());
        options.setConnectionTimeout(properties.getConnectionTimeout());
        options.setKeepAliveInterval(properties.getKeepAliveInterval());
        options.setMaxInflight(properties.getMaxInflight());
        if (properties.getUsername() != null && !properties.getUsername().isEmpty()) {
            options.setUserName(properties.getUsername());
        }
        if (properties.getPassword() != null && !properties.getPassword().isEmpty()) {
            options.setPassword(properties.getPassword().toCharArray());
        }
        if (properties.getWillTopic() != null && !properties.getWillTopic().isEmpty()) {
            options.setWill(properties.getWillTopic(),
                    properties.getWillPayload().getBytes(StandardCharsets.UTF_8),
                    properties.getPublishQos(), false);
        }
        return options;
    }
}
