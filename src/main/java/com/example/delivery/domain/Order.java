package com.example.delivery.domain;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class Order {
    private int id;
    private String name;
    private String description;
    private double totalPrice;

    public Order(int id, String name, double totalPrice, String description) {
        this.id = id;
        this.name = name;
        this.totalPrice = totalPrice;
        this.description = description;
    }


}

