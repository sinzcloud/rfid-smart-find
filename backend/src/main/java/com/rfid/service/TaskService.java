package com.rfid.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.rfid.config.MqttProperties;

@Service
public class TaskService {

    private static final String TARGET_KEY = "target:epc";

    private final RedisTemplate<String, String> redis;
    private final MqttService mqttService;
    private final MqttProperties mqttProperties;
    private final TaskStateService taskStateService;

    public TaskService(RedisTemplate<String, String> redis,
                       MqttService mqttService,
                       MqttProperties mqttProperties,
                       TaskStateService taskStateService) {
        this.redis = redis;
        this.mqttService = mqttService;
        this.mqttProperties = mqttProperties;
        this.taskStateService = taskStateService;
    }

    public void startFindTask(String epc) {
        startFindTask(epc, null);
    }

    public void startFindTask(String epc, String stationId) {
        redis.opsForValue().set(TARGET_KEY, epc);
        mqttService.publish(resolveTaskTopic(stationId), createPayload(epc, stationId));
        taskStateService.keepState(epc, TaskState.QUEUED, "任务已排队，等待基站响应");
        taskStateService.keepState(epc, TaskState.SCANNING, "附近基站正在扫描");
    }

    public String getTargetEpc() {
        return redis.opsForValue().get(TARGET_KEY);
    }

    private String resolveTaskTopic(String stationId) {
        if (stationId == null || stationId.trim().isEmpty()) {
            return mqttProperties.getTaskTopic();
        }
        return "rfid/task/" + stationId.trim();
    }

    private String createPayload(String epc, String stationId) {
        if (stationId == null || stationId.trim().isEmpty()) {
            return String.format("{\"cmd\":\"find\",\"epc\":\"%s\"}", epc);
        }
        return String.format("{\"cmd\":\"find\",\"epc\":\"%s\",\"stationId\":\"%s\"}",
                epc, stationId.trim());
    }
}
