package com.ordering;

import com.ordering.dto.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class Util {

    public static OrderDto createDto(ProductNameEnum productName, PackageNameEnum packageName) {
        OrderDto dto = new OrderDto();

        ProductDto productDto = new ProductDto();
        productDto.setProductName(productName);
        productDto.setPackageName(packageName);
        productDto.setStatus(StatusProductEnum.Approved);

        ClientDto clientDto = new ClientDto();
        clientDto.setInstallationDate(LocalDateTime.now());
        clientDto.setInstallationAddress("address 1");
        clientDto.setPhoneNumber("123");
        clientDto.setFirstName("John");
        clientDto.setLastName("Smith");
        clientDto.setEmail("test@test.com");
        clientDto.setClientId(UUID.randomUUID());

        dto.setOrderId(UUID.randomUUID());
        dto.setCreatedOn(LocalDateTime.now());
        dto.setProducts(new ArrayList<>());
        dto.setClient(clientDto);
        dto.getProducts().add(productDto);

        return dto;
    }
}
