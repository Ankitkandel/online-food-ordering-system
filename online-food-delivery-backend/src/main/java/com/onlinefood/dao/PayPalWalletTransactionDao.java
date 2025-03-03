package com.onlinefood.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.onlinefood.entity.PayPalWalletTransaction;
import com.onlinefood.entity.User;

@Repository
public interface PayPalWalletTransactionDao extends JpaRepository<PayPalWalletTransaction, Integer> {

	List<PayPalWalletTransaction> findByCustomerOrderByIdDesc(User customer);

	PayPalWalletTransaction findByTokenAndType(String token, String type);

}
