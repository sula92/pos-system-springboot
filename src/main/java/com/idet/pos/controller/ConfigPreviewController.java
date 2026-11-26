package com.idet.pos.controller;

import com.idet.pos.config.PosConfigurationProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
public class ConfigPreviewController {

    private final PosConfigurationProperties posConfigurationProperties;

    public ConfigPreviewController(PosConfigurationProperties posConfigurationProperties) {
        this.posConfigurationProperties = posConfigurationProperties;
    }

    @GetMapping
    public Map<String, Object> getPosConfiguration() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("storeName", defaultIfBlank(posConfigurationProperties.getStoreName(), "POS Store"));
        response.put("currency", defaultIfBlank(posConfigurationProperties.getCurrency(), "USD"));
        response.put("maxItemsPerOrder", posConfigurationProperties.getMaxItemsPerOrder());
        return response;
    }

    private String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}

