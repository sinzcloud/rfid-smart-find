package com.rfid.service;

import com.rfid.config.MqttProperties;
import com.rfid.entity.TagDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RfidService {

    private static final Logger logger = LoggerFactory.getLogger(RfidService.class);

    private final RedisTemplate<String, String> redis;
    private final MqttService mqttService;
    private final MqttProperties mqttProperties;
    private final TagRegistry tagRegistry;
    private final TaskStateService taskStateService;

    public RfidService(RedisTemplate<String, String> redis,
                       MqttService mqttService,
                       MqttProperties mqttProperties,
                       TagRegistry tagRegistry,
                       TaskStateService taskStateService) {
        this.redis = redis;
        this.mqttService = mqttService;
        this.mqttProperties = mqttProperties;
        this.tagRegistry = tagRegistry;
        this.taskStateService = taskStateService;
    }

    public void handle(TagDTO dto) {
        tagRegistry.record(dto);
        String target = redis.opsForValue().get("target:epc");
        if (target == null || !dto.getEpc().equals(target)) {
            return;
        }

        logger.info("target {} detected by device {}", dto.getEpc(), dto.getDeviceId());
        taskStateService.keepState(dto.getEpc(), TaskState.FOUND, "目标在基站被发现");
        activate(dto);
        taskStateService.keepState(dto.getEpc(), TaskState.ACTIVATED, "声光灯已触发");
        redis.delete("target:epc");
        taskStateService.keepState(dto.getEpc(), TaskState.COMPLETED, "任务完成");
    }

    private void activate(TagDTO dto) {
        String topic = mqttProperties.getActuatorTopicPrefix() + dto.getDeviceId();
        String payload = String.format("{\"cmd\":\"locate\",\"epc\":\"%s\",\"rssi\":%d}",
                dto.getEpc(), dto.getRssi());
        mqttService.publish(topic, payload);
        logger.info("sent actuator command to {}", dto.getDeviceId());
    }
}
