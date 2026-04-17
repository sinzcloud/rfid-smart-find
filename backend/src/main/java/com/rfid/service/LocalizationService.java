package com.rfid.service;

import com.rfid.entity.TagReading;
import com.rfid.persistence.entity.StationEntity;
import com.rfid.repository.StationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LocalizationService {

    private final StationRepository stationRepository;

    public LocalizationService(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    public LocalizationResult estimate(List<TagReading> history) {
        if (history == null || history.isEmpty()) {
            return LocalizationResult.empty();
        }

        Map<String, StationAggregate> aggregates = new HashMap<>();
        for (TagReading reading : history) {
            if (reading.getDeviceId() == null) {
                continue;
            }

            StationAggregate aggregate = aggregates
                    .computeIfAbsent(reading.getDeviceId(), id -> new StationAggregate());
            aggregate.addRssi(reading.getRssi());
        }

        if (aggregates.isEmpty()) {
            return fallback(history.get(0));
        }

        double totalWeight = 0;
        double weightedX = 0;
        double weightedY = 0;
        String bestDevice = null;
        double bestWeight = -1;
        List<String> devices = new ArrayList<>();

        for (Map.Entry<String, StationAggregate> entry : aggregates.entrySet()) {
            String deviceId = entry.getKey();
            StationEntity station = stationRepository.findByStationId(deviceId).orElse(null);
            if (station == null) {
                continue;
            }

            double avgRssi = entry.getValue().average();
            double weight = Math.max(1, 120 + avgRssi);

            weightedX += station.getX() * weight;
            weightedY += station.getY() * weight;
            totalWeight += weight;
            devices.add(deviceId);

            if (weight > bestWeight) {
                bestWeight = weight;
                bestDevice = deviceId;
            }
        }

        if (totalWeight == 0 || bestDevice == null) {
            return fallback(history.get(0));
        }

        String label = stationRepository.findByStationId(bestDevice).map(StationEntity::getLabel).orElse(null);
        if (label == null || label.isEmpty()) {
            label = "未知位置";
        }

        return new LocalizationResult(weightedX / totalWeight,
                weightedY / totalWeight,
                label,
                devices.toArray(new String[0]));
    }

    private LocalizationResult fallback(TagReading reading) {
        StationEntity station = stationRepository.findByStationId(reading.getDeviceId()).orElse(null);
        if (station == null) {
            return LocalizationResult.empty();
        }
        String label = station.getLabel();
        if (label == null || label.isEmpty()) {
            label = "未知位置";
        }
        double x = station.getX() == null ? 0 : station.getX();
        double y = station.getY() == null ? 0 : station.getY();
        return new LocalizationResult(x,
                y,
                label,
                new String[]{reading.getDeviceId()});
    }

    private static class StationAggregate {
        private double sum;
        private int count;

        void addRssi(double rssi) {
            sum += rssi;
            count++;
        }

        double average() {
            return count == 0 ? 0 : sum / count;
        }
    }

    public static class LocalizationResult {
        private final double x;
        private final double y;
        private final String label;
        private final String[] contributingDevices;

        public LocalizationResult(double x, double y, String label, String[] contributingDevices) {
            this.x = x;
            this.y = y;
            this.label = label;
            this.contributingDevices = contributingDevices;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public String getLabel() {
            return label;
        }

        public String[] getContributingDevices() {
            return contributingDevices;
        }

        static LocalizationResult empty() {
            return new LocalizationResult(0, 0, "未知位置", new String[0]);
        }
    }
}
