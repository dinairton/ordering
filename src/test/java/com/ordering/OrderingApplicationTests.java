package com.ordering;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.mariadb.MariaDBContainer;

@SpringBootTest
class OrderingApplicationTests {

    @Container
    @ServiceConnection
    static MariaDBContainer mariaDB =
            new MariaDBContainer("mariadb:11.4")
                    .withUsername("root")
                    .withPassword("root");

    @Test
    void contextLoads() {
    }

}
