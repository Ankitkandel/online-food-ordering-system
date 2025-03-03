package com.onlinefood.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity
public class PayPalWalletTransaction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	private String returnURL;

	private String token;

	private String payerId;

	private String paymentId;

	private BigDecimal amount;

	@ManyToOne
	@JoinColumn(name = "customer_id")
	private User customer;

	private String dateTime;
	
	private String type;
	
	private String status;

}
