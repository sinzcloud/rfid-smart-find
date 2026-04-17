package com.rfid.config;

import com.rfid.service.BindingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class BindingSeedInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(BindingSeedInitializer.class);

    private final BindingService bindingService;

    @Value("${binding.seed.enabled:false}")
    private boolean seedEnabled;

    public BindingSeedInitializer(BindingService bindingService) {
        this.bindingService = bindingService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            logger.info("Binding seed disabled by config.");
            return;
        }

        upsert("SKU-1001", "E2000017221101441890A001", "001");
        upsert("SKU-1002", "E2000017221101441890A002", "001");
        upsert("SKU-1003", "E2000017221101441890A003", "001");
        upsert("SKU-2001", "E2000017221101441890B001", "002");
        upsert("SKU-2002", "E2000017221101441890B002", "002");
        upsert("SKU-2003", "E2000017221101441890B003", "002");
        upsert("SKU-3001", "E2000017221101441890C001", "003");
        upsert("SKU-3002", "E2000017221101441890C002", "003");
        upsert("SKU-3003", "E2000017221101441890C003", "003");

        logger.info("Seeded default product bindings for test page.");
    }

    private void upsert(String productCode, String epc, String stationId) {
        bindingService.upsert(productCode, epc, stationId);
    }
}
