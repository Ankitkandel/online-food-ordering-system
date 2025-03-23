package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import com.onlinefood.dao.PayPalWalletTransactionDao;
import com.onlinefood.entity.PayPalWalletTransaction;
import com.onlinefood.entity.User;
import com.onlinefood.utility.Constants.PayPalTransactionStatus;
import com.onlinefood.utility.Constants.PayPalTransactionType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class PayPalWalletTransactionServiceImplTest {

    @Mock
    private PayPalWalletTransactionDao transactionDao;

    @InjectMocks
    private PayPalWalletTransactionServiceImpl transactionService;

    private PayPalWalletTransaction transaction;
    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = new User();
        user.setId(1);
        user.setFirstName("Test");
        user.setLastName("User");

        transaction = new PayPalWalletTransaction();
        transaction.setId(1);
        transaction.setCustomer(user);
        transaction.setAmount(new BigDecimal("50.00"));
        transaction.setToken("abc123");
        transaction.setType(PayPalTransactionType.PAYMENT.value());
        transaction.setStatus(PayPalTransactionStatus.SUCCESS.value());
        transaction.setDateTime("2025-03-22 12:00:00");
    }

    @Test
    void testAddTransaction() {
        when(transactionDao.save(transaction)).thenReturn(transaction);

        PayPalWalletTransaction saved = transactionService.addTransaction(transaction);

        assertNotNull(saved);
        assertEquals("abc123", saved.getToken());
        assertEquals(new BigDecimal("50.00"), saved.getAmount());
        verify(transactionDao, times(1)).save(transaction);
    }

    @Test
    void testGetByCustomer() {
        List<PayPalWalletTransaction> mockList = Arrays.asList(transaction);
        when(transactionDao.findByCustomerOrderByIdDesc(user)).thenReturn(mockList);

        List<PayPalWalletTransaction> result = transactionService.getByCustomer(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("abc123", result.get(0).getToken());
        verify(transactionDao, times(1)).findByCustomerOrderByIdDesc(user);
    }

    @Test
    void testGetByTokenAndType() {
        when(transactionDao.findByTokenAndType("abc123", PayPalTransactionType.PAYMENT.value())).thenReturn(transaction);

        PayPalWalletTransaction result = transactionService.getByTokenAndType("abc123",PayPalTransactionType.PAYMENT.value());

        assertNotNull(result);
        assertEquals("abc123", result.getToken());
        assertEquals(PayPalTransactionType.PAYMENT.value(), result.getType());
        verify(transactionDao, times(1)).findByTokenAndType("abc123", PayPalTransactionType.PAYMENT.value());
    }
}
