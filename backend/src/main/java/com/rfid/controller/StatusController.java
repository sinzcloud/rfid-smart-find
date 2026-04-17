package com.rfid.controller;

import com.rfid.entity.TagStatus;
import com.rfid.service.TagRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rfid")
public class StatusController {

    private final TagRegistry tagRegistry;

    public StatusController(TagRegistry tagRegistry) {
        this.tagRegistry = tagRegistry;
    }

    @GetMapping("/status")
    public ResponseEntity<TagStatus> status(@RequestParam String epc) {
        TagStatus tagStatus = tagRegistry.get(epc);
        if (tagStatus == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tagStatus);
    }
}
