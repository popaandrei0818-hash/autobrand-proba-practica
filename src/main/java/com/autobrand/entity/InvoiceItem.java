package com.autobrand.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceItem {

    private String code;

    private String name;

    private Double price;

    private String currency;

    private Integer quantity;
}
