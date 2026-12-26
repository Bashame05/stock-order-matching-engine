package com.makar.api;

import com.makar.api.controller.EngineController;
import com.makar.api.dto.OrderResponseDto;
import com.makar.api.dto.limitorder.LimitOrderRequestDto;
import com.makar.api.service.EngineService;
import com.makar.engine.enums.OrderStatus;
import com.makar.engine.enums.Side;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EngineController.class)
public class EngineControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EngineService engineService;

    @Test
    void placeLimitOrderReturns200AndTheResult() throws Exception {
        OrderResponseDto fixed = new OrderResponseDto(1L, List.of(), 10, OrderStatus.NEW);
        when(engineService.placeLimitOrder(any(LimitOrderRequestDto.class))).thenReturn(fixed);

        mockMvc.perform(post("/orders/limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"side":"BUY","price":100.05,"quantity":10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.remainingQuantity").value(10))
                .andExpect(jsonPath("$.orderStatus").value("NEW"));

    }
    @ParameterizedTest
    @ValueSource(strings = {
            """
            {"side":"BUY","quantity":10}
            """,
            """
            {"side":"BUY","price":100.05,"quantity":0}
            """,
            """
            {"price":100.05,"quantity":10}
            """,
            """
            {"side":"BYU","price":100.05,"quantity":10}
            """,
            """
            {"side":
            """
    })
    void badRequestsReturn400(String body) throws Exception {
        mockMvc.perform(post("/orders/limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}