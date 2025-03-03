package com.onlinefood.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderedFoodDetail {

	private String item;

	private int quantity;

	private BigDecimal unitPrice;

	private BigDecimal totalPrice;

}
