package com.ordering.controller;


import com.ordering.dto.OrderDto;
import com.ordering.service.OrderingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value="/api/ordering")
@RequiredArgsConstructor
public class OrderingController {

    private static final Logger logger = LoggerFactory.getLogger(OrderingController.class);

    private final OrderingService orderingService;

    @PostMapping(value="/create")
    public ResponseEntity<OrderDto> create(@Valid @RequestBody OrderDto dto) {
        logger.info("Processing ordering....");
        return ResponseEntity.ok(orderingService.process(dto));
    }

}
