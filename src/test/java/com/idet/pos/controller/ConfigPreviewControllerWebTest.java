package com.idet.pos.controller;

import com.idet.pos.config.PosConfigurationProperties;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigPreviewControllerWebTest {

    @Test
    void getPosConfiguration_returnsConfiguredValues() {
        PosConfigurationProperties properties = new PosConfigurationProperties();
        properties.setStoreName("Demo Store");
        properties.setCurrency("USD");
        properties.setMaxItemsPerOrder(10);

        ConfigPreviewController controller = new ConfigPreviewController(properties);
        Map<String, Object> response = controller.getPosConfiguration();

        assertEquals("Demo Store", response.get("storeName"));
        assertEquals("USD", response.get("currency"));
        assertEquals(10, response.get("maxItemsPerOrder"));
    }
}

