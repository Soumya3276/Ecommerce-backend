package com.telusko.SpringEcom.model.DTO;

public record OrderItemRequest(
        int productId,
        int quantity) {
}
