package com.onlinefood.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.onlinefood.dao.PayPalWalletTransactionDao;
import com.onlinefood.entity.PayPalWalletTransaction;
import com.onlinefood.entity.User;

@Service
public class PayPalWalletTransactionServiceImpl implements PayPalWalletTransactionService {

	@Autowired
	private PayPalWalletTransactionDao payPalWalletTransactionDao;

	@Override
	public PayPalWalletTransaction addTransaction(PayPalWalletTransaction transaction) {
		// TODO Auto-generated method stub
		return payPalWalletTransactionDao.save(transaction);
	}

	@Override
	public List<PayPalWalletTransaction> getByCustomer(User customer) {
		// TODO Auto-generated method stub
		return payPalWalletTransactionDao.findByCustomerOrderByIdDesc(customer);
	}

	@Override
	public PayPalWalletTransaction getByTokenAndType(String token, String type) {
		// TODO Auto-generated method stub
		return payPalWalletTransactionDao.findByTokenAndType(token, type);
	}

}
