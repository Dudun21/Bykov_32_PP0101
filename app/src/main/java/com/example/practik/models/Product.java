package com.example.practik.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private int id;
    private String barcode;
    private String name;
    private String category;
    private String productionDate;
    private String expireDate;
    private String status;
    private int quantity;
    private double price;
}