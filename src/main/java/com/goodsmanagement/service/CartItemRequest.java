package com.goodsmanagement.service;

/**
 * Request item representing a product and quantity to include in an order.
 */
public record CartItemRequest(Long productId, Integer quantity) {
}
