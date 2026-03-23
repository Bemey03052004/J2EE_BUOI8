package com.example.BaiTap2.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Integer productId;
    private String name;
    private Long price;
    private int quantity;
    private String imageUrl;
}
