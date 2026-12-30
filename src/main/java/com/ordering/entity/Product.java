package com.ordering.entity;


import com.ordering.dto.PackageNameEnum;
import com.ordering.dto.ProductNameEnum;
import com.ordering.dto.StatusProductEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductNameEnum productName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackageNameEnum packageName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProductEnum status;
}
