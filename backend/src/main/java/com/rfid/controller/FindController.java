package com.rfid.controller;

import com.rfid.entity.ProductBinding;
import com.rfid.service.BindingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.rfid.service.TaskService;

@RestController
@RequestMapping("/rfid")
public class FindController {

    private final TaskService taskService;
    private final BindingService bindingService;

    public FindController(TaskService taskService, BindingService bindingService) {
        this.taskService = taskService;
        this.bindingService = bindingService;
    }

    @PostMapping("/find")
    public ResponseEntity<String> find(@RequestParam String epc) {
        taskService.startFindTask(epc);
        return ResponseEntity.ok("find task queued");
    }

    @PostMapping("/notify")
    public ResponseEntity<?> notifyByProductCode(@RequestParam String productCode) {
        if (productCode == null || productCode.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("productCode is required");
        }
        ProductBinding binding = bindingService.getByProductCode(productCode);
        if (binding == null) {
            return ResponseEntity.notFound().build();
        }
        taskService.startFindTask(binding.getEpc(), binding.getStationId());
        return ResponseEntity.ok(binding);
    }
}
