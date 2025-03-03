package com.onlinefood.service;

import java.util.List;

import com.onlinefood.entity.PayPalWalletTransaction;
import com.onlinefood.entity.User;

public interface PayPalWalletTransactionService {

	PayPalWalletTransaction addTransaction(PayPalWalletTransaction transaction);
	
	List<PayPalWalletTransaction> getByCustomer(User customer);
	
	PayPalWalletTransaction getByTokenAndType(String token, String type);
	
}
