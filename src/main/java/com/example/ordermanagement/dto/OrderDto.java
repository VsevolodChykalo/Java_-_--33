package com.example.ordermanagement.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.example.ordermanagement.entity.Order;
import com.example.ordermanagement.entity.OrderItem;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long orderId;
    private LocalDateTime orderDate;
    private String status;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private List<OrderItemDto> items;
    private String notes;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static OrderDto fromEntity(Order order) {
        return OrderDto.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .customerId(order.getCustomer() != null ? order.getCustomer().getUserId() : null)
                .customerName(order.getCustomer() != null ? order.getCustomer().getName() : null)
                .customerEmail(order.getCustomer() != null ? order.getCustomer().getEmail() : null)
                .items(order.getItems() != null ? 
                    order.getItems().stream()
                        .map(OrderItemDto::fromEntity)
                        .collect(Collectors.toList()) : null)
                .notes(order.getNotes())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OrderItemDto {
    private Long orderItemId;
    private Integer quantity;
    private BigDecimal price;
    private Long productId;
    private String productName;
    private BigDecimal subTotal;
    private LocalDateTime createdAt;

    public static OrderItemDto fromEntity(OrderItem item) {
        return OrderItemDto.builder()
                .orderItemId(item.getOrderItemId())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .productId(item.getProduct() != null ? item.getProduct().getProductId() : null)
                .productName(item.getProduct() != null ? item.getProduct().getName() : null)
                .subTotal(item.getSubTotal())
                .createdAt(item.getCreatedAt())
                .build();
    }
}
