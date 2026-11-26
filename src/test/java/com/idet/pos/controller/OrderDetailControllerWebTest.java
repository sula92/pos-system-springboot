package com.idet.pos.controller;

import com.idet.pos.dto.OrderDetailDTO;
import com.idet.pos.exception.handler.GlobalExceptionHandler;
import com.idet.pos.service.OrderDetailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderDetailControllerWebTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        OrderDetailService orderDetailService = mock(OrderDetailService.class);
        List<OrderDetailDTO> rows = List.of(new OrderDetailDTO("O001", "I001", 2, 10.0));

        when(orderDetailService.findByOrderId("O001")).thenReturn(rows);
        when(orderDetailService.findByOrderIdWithOrderGraph("O001")).thenReturn(rows);
        when(orderDetailService.findByOrderIdJoinFetchOrder("O001")).thenReturn(rows);
        when(orderDetailService.findByOrderIdNative("O001")).thenReturn(rows);
        when(orderDetailService.sumOrderedQtyByItemCodeNative("I001")).thenReturn(5);

        OrderDetailController controller = new OrderDetailController();
        ReflectionTestUtils.setField(controller, "orderDetailService", orderDetailService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void orderDetailEndpoints_returnOk() throws Exception {
        mockMvc.perform(get("/order-detail/by-order").param("orderId", "O001"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/order-detail/by-order-graph").param("orderId", "O001"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/order-detail/by-order-join-fetch").param("orderId", "O001"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/order-detail/by-order-native").param("orderId", "O001"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/order-detail/sum-qty-native").param("itemCode", "I001"))
                .andExpect(status().isOk());
    }
}

