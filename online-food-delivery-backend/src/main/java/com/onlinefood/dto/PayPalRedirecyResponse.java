package com.onlinefood.dto;

public class PayPalRedirecyResponse extends CommonApiResponse {

	private String redirectTo;

	public String getRedirectTo() {
		return redirectTo;
	}

	public void setRedirectTo(String redirectTo) {
		this.redirectTo = redirectTo;
	}

}
