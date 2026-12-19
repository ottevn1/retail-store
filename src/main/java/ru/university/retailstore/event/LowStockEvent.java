package ru.university.retailstore.event;

public record LowStockEvent(Long productId, String title, Long storeId, int quantity) {}
