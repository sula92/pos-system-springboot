package com.idet.pos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idet.pos.dto.InventoryDTO;
import com.idet.pos.exception.handler.GlobalExceptionHandler;
import com.idet.pos.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InventoryControllerWebTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        InventoryService inventoryService = mock(InventoryService.class);
        when(inventoryService.findInventory("I001")).thenReturn(new InventoryDTO("I001", 10));
        when(inventoryService.findAllInventories()).thenReturn(List.of(new InventoryDTO("I001", 10)));
        when(inventoryService.createInventory(any(InventoryDTO.class))).thenReturn(new InventoryDTO("I001", 100));
        when(inventoryService.updateInventory(any(InventoryDTO.class))).thenReturn(new InventoryDTO("I001", 90));
        when(inventoryService.findInventoryStockViews()).thenReturn(List.of());
        when(inventoryService.findInventoryStockValueViews()).thenReturn(List.of());
        when(inventoryService.findLowStock(10)).thenReturn(List.of(new InventoryDTO("I001", 10)));
        when(inventoryService.findInStockAbove(0)).thenReturn(List.of(new InventoryDTO("I001", 10)));
        when(inventoryService.findInStockNative()).thenReturn(List.of(new InventoryDTO("I001", 10)));
        when(inventoryService.findInventoryForUpdate("I001")).thenReturn(new InventoryDTO("I001", 10));

        InventoryController controller = new InventoryController();
        ReflectionTestUtils.setField(controller, "inventoryService", inventoryService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void inventoryEndpoints_returnExpectedStatuses() throws Exception {
        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory").param("code", "I001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCode").value("I001"));

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new InventoryDTO("I001", 100))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Inventory created successfully"));

        mockMvc.perform(put("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new InventoryDTO("I001", 90))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory/stock-view"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory/stock-value-view"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory/low-stock").param("maxQty", "10"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory/in-stock").param("minQty", "0"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory/in-stock-native"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory/for-update").param("code", "I001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCode").value("I001"));
    }
}

