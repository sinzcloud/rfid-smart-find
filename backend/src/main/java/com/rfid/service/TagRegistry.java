package com.rfid.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rfid.entity.TagDTO;
import com.rfid.entity.TagReading;
import com.rfid.entity.TagStatus;
import com.rfid.websocket.TagStatusWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class TagRegistry {

    private static final Logger logger = LoggerFactory.getLogger(TagRegistry.class);
    private static final String KEY_PREFIX = "tag:";
    private static final String HISTORY_PREFIX = "tag:history:";
    private static final int HISTORY_LIMIT = 5;

    private final RedisTemplate<String, String> redis;
    private final ObjectMapper objectMapper;
    private final LocalizationService localizationService;
    private final TaskStateService taskStateService;
    private final TagStatusWebSocketHandler webSocketHandler;

    public TagRegistry(RedisTemplate<String, String> redis,
                       ObjectMapper objectMapper,
                       LocalizationService localizationService,
                       TaskStateService taskStateService,
                       TagStatusWebSocketHandler webSocketHandler) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.localizationService = localizationService;
        this.taskStateService = taskStateService;
        this.webSocketHandler = webSocketHandler;
    }

    public void record(TagDTO dto) {
        TagStatus status = buildStatus(dto);
        persistStatus(status);
        webSocketHandler.broadcast(status);
    }

    public TagStatus get(String epc) {
        String payload = redis.opsForValue().get(KEY_PREFIX + epc);
        if (payload == null) {
            return null;
        }
        try {
            return objectMapper.readValue(payload, TagStatus.class);
        } catch (JsonProcessingException e) {
            logger.warn("Unable to deserialize stored status for {}", epc, e);
            return null;
        }
    }

    private TagStatus buildStatus(TagDTO dto) {
        TagStatus status = new TagStatus();
        status.setEpc(dto.getEpc());
        status.setDeviceId(dto.getDeviceId());
        status.setRssi(dto.getRssi());
        status.setLastSeen(System.currentTimeMillis());

        List<TagReading> history = appendHistory(dto);
        LocalizationService.LocalizationResult localization = localizationService.estimate(history);
        status.setEstimatedX(localization.getX());
        status.setEstimatedY(localization.getY());
        status.setLocationLabel(localization.getLabel());
        status.setRecentDevices(localization.getContributingDevices());

        TaskStateRecord record = taskStateService.get(dto.getEpc());
        if (record != null) {
            status.setTaskState(record.getState().name());
            status.setTaskMessage(record.getMessage());
        }

        return status;
    }

    private void persistStatus(TagStatus status) {
        try {
            String payload = objectMapper.writeValueAsString(status);
            redis.opsForValue().set(KEY_PREFIX + status.getEpc(), payload);
        } catch (JsonProcessingException e) {
            logger.warn("Unable to serialize tag status for {}", status.getEpc(), e);
        }
    }

    private List<TagReading> appendHistory(TagDTO dto) {
        TagReading reading = TagReading.from(dto);
        String historyKey = HISTORY_PREFIX + dto.getEpc();
        try {
            redis.opsForList().leftPush(historyKey, objectMapper.writeValueAsString(reading));
            redis.opsForList().trim(historyKey, 0, HISTORY_LIMIT - 1);
        } catch (JsonProcessingException e) {
            logger.warn("Unable to store tag reading history for {}", dto.getEpc(), e);
        }

        List<String> rawHistory = redis.opsForList().range(historyKey, 0, -1);
        if (rawHistory == null || rawHistory.isEmpty()) {
            return Collections.singletonList(reading);
        }

        List<TagReading> readings = new ArrayList<>(rawHistory.size());
        for (String item : rawHistory) {
            if (item == null) continue;
            try {
                readings.add(objectMapper.readValue(item, TagReading.class));
            } catch (JsonProcessingException e) {
                logger.warn("Unable to parse stored reading for {}", dto.getEpc(), e);
            }
        }
        if (readings.isEmpty()) {
            readings.add(reading);
        }
        return readings;
    }
}
