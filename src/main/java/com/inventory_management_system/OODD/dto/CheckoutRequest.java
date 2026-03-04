package com.inventory_management_system.OODD.dto;

import lombok.Data;
import java.util.List;

@Data
public class CheckoutRequest {

    private Long branchId;
    private List<Item> items;

    @Data
    public static class Item {
        private Long productId;
        private Integer quantity;
    }
}