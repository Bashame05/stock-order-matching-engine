package com.makar.api.controller;

import com.makar.api.dto.OrderResponseDto;
import com.makar.api.dto.limitorder.LimitOrderRequestDto;
import com.makar.api.service.EngineService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class EngineController {
    private final EngineService engineService;
    public EngineController(EngineService engineService) {
        this.engineService = engineService;
    }

    @PostMapping("/limit")
    public ResponseEntity<OrderResponseDto> placeLimitOrder(@Valid @RequestBody LimitOrderRequestDto limitOrderRequestDto) {
        return ResponseEntity.ok(engineService.placeLimitOrder(limitOrderRequestDto));
    }
}
