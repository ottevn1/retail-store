package ru.university.retailstore.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Роль: ADMIN — администратор, MANAGER — управляющий, CASHIER — кассир")
public enum Role { ADMIN, MANAGER, CASHIER }
