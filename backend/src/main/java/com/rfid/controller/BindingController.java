package com.rfid.controller;

import com.rfid.entity.ProductBinding;
import com.rfid.service.BindingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rfid")
public class BindingController {

    private final BindingService bindingService;

    public BindingController(BindingService bindingService) {
        this.bindingService = bindingService;
    }

    @PostMapping("/bind")
    public ResponseEntity<?> bind(@RequestParam String productCode,
                                  @RequestParam String epc,
                                  @RequestParam String stationId) {
        if (isBlank(productCode) || isBlank(epc) || isBlank(stationId)) {
            return ResponseEntity.badRequest().body("productCode, epc, stationId are required");
        }
        ProductBinding binding = bindingService.upsert(productCode, epc, stationId);
        return ResponseEntity.ok(binding);
    }

    @GetMapping("/bind")
    public ResponseEntity<?> getBinding(@RequestParam String productCode) {
        if (isBlank(productCode)) {
            return ResponseEntity.badRequest().body("productCode is required");
        }
        ProductBinding binding = bindingService.getByProductCode(productCode);
        if (binding == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(binding);
    }

    @PostMapping("/pickup")
    public ResponseEntity<?> pickup(@RequestParam String productCode) {
        if (isBlank(productCode)) {
            return ResponseEntity.badRequest().body("productCode is required");
        }
        ProductBinding removed = bindingService.pickupByProductCode(productCode);
        if (removed == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(removed);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
