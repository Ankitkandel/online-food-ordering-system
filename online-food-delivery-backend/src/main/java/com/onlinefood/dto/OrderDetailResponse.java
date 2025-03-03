package com.onlinefood.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class OrderDetailResponse extends CommonApiResponse {

	private String orderId;

	private String orderTime;

	private BigDecimal totalBill;

	private List<OrderedFoodDetail> orders = new ArrayList<>();

}
