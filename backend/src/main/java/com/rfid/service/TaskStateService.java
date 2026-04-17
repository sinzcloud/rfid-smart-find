package com.rfid.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class TaskStateService {

    private static final Logger logger = LoggerFactory.getLogger(TaskStateService.class);
    private static final String STATE_KEY_PREFIX = "task:state:";
    private static final String RECORD_KEY_PREFIX = "task:record:";

    private final RedisTemplate<String, String> redis;
    private final ObjectMapper objectMapper;

    public TaskStateService(RedisTemplate<String, String> redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public void keepState(String epc, TaskState state, String message) {
        redis.opsForValue().set(stateKey(epc), state.name());
        TaskStateRecord record = new TaskStateRecord(state, message, System.currentTimeMillis());
        try {
            redis.opsForValue().set(recordKey(epc), objectMapper.writeValueAsString(record));
        } catch (JsonProcessingException e) {
            logger.warn("failed to persist task state for {}", epc, e);
        }
    }

    public TaskStateRecord get(String epc) {
        String raw = redis.opsForValue().get(recordKey(epc));
        if (raw == null) {
            return null;
        }
        try {
            return objectMapper.readValue(raw, TaskStateRecord.class);
        } catch (JsonProcessingException e) {
            logger.warn("failed to parse task state for {}", epc, e);
            return null;
        }
    }

    public long getStateTimestamp(String epc) {
        TaskStateRecord record = get(epc);
        return record == null ? 0 : record.getUpdatedAt();
    }

    public TaskState name(String epc) {
        String raw = redis.opsForValue().get(stateKey(epc));
        if (raw == null) {
            return null;
        }
        try {
            return TaskState.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String stateKey(String epc) {
        return STATE_KEY_PREFIX + epc;
    }

    private String recordKey(String epc) {
        return RECORD_KEY_PREFIX + epc;
    }
}
