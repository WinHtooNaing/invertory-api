package com.inventory_management_system.OODD.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "branch_products",
        uniqueConstraints = @UniqueConstraint(columnNames = {"branch_id","product_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer quantity;

    @ManyToOne
    @JoinColumn(name="branch_id")
    private Branch branch;

    @ManyToOne
    @JoinColumn(name="product_id")
    private Product product;
}