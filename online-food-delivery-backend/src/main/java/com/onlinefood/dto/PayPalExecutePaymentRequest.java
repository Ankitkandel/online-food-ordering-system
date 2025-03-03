package com.onlinefood.dto;

public class PayPalExecutePaymentRequest {

	private String paymentId;

	private String payerId;

	private String token;

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	public String getPayerId() {
		return payerId;
	}

	public void setPayerId(String payerId) {
		this.payerId = payerId;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	@Override
	public String toString() {
		return "PayPalExecutePaymentRequest [paymentId=" + paymentId + ", payerId=" + payerId + ", token=" + token
				+ "]";
	}

	
}
