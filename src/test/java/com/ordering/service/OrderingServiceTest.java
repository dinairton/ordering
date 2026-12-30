package com.ordering.service;

import com.ordering.Util;
import com.ordering.dto.OrderDto;
import com.ordering.dto.PackageNameEnum;
import com.ordering.dto.ProductNameEnum;
import com.ordering.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mariadb.MariaDBContainer;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest
@Transactional
public class OrderingServiceTest {

    @Container
    @ServiceConnection
    static MariaDBContainer mariaDB =
            new MariaDBContainer("mariadb:11.4")
                    .withUsername("root")
                    .withPassword("root");

    @Autowired
    private OrderingService service;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void createOrder() {
        OrderDto dto = Util.createDto(ProductNameEnum.Internet, PackageNameEnum.Internet_1Gbps);

        dto = service.create(dto);

        assertTrue(orderRepository.findById(dto.getOrderId()).isPresent());
    }
}
