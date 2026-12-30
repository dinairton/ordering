package com.ordering.service;

import com.ordering.dto.ClientDto;
import com.ordering.dto.OrderDto;
import com.ordering.dto.ProductDto;
import com.ordering.dto.StatusProductEnum;
import com.ordering.entity.Client;
import com.ordering.entity.Order;
import com.ordering.entity.Product;
import com.ordering.repository.ClientRepository;
import com.ordering.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class OrderingService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;

    public OrderDto process(OrderDto orderDto) {

        ClientDto clientDto = orderDto.getClient();
        Client client = new Client();
        client.setId(clientDto.getClientId());
        client.setFirstName(clientDto.getFirstName());
        client.setLastName(clientDto.getLastName());
        client.setEmail(clientDto.getEmail());
        client.setPhoneNumber(clientDto.getPhoneNumber());
        client.setInstallationAddress(clientDto.getInstallationAddress());
        client.setInstallationDate(clientDto.getInstallationDate());

        Order order = new Order();
        order.setClient(clientRepository.save(client));
        order.setId(orderDto.getOrderId());
        order.setProducts(new ArrayList<>());
        order.setCreatedOn(orderDto.getCreatedOn());

        for(ProductDto productDto: orderDto.getProducts()) {
            Product product = new Product();
            product.setOrder(order);
            product.setProductName(productDto.getProductName());
            product.setPackageName(productDto.getPackageName());
            product.setStatus(productDto.getStatus());

            order.getProducts().add(product);
        }

        orderRepository.save(order);

        return orderDto;
    }
}
