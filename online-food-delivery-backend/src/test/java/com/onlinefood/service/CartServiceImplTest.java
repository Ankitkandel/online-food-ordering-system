package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.onlinefood.dao.CartDao;
import com.onlinefood.entity.Cart;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.User;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

	@Mock
	private CartDao cartDao;

	@InjectMocks
	private CartServiceImpl cartService;

	private Cart cart;
	private User user;
	private Food food;

	@BeforeEach
	void setUp() {
		user = new User();
		user.setId(1);

		food = new Food();
		food.setId(1);

		cart = new Cart();
		cart.setId(1);
		cart.setUser(user);
		cart.setFood(food);
		cart.setQuantity(2);
		cart.setAddedTime("1711076400"); // example epoch
	}

	@Test
	void testAddToCart() {
		List<Cart> cartList = Arrays.asList(cart);
		when(cartDao.saveAll(cartList)).thenReturn(cartList);

		List<Cart> result = cartService.addToCart(cartList);

		assertEquals(1, result.size());
		assertEquals(cart, result.get(0));
		verify(cartDao, times(1)).saveAll(cartList);
	}

	@Test
	void testUpdateCart() {
		when(cartDao.save(cart)).thenReturn(cart);

		Cart updatedCart = cartService.updateCart(cart);

		assertEquals(cart.getQuantity(), updatedCart.getQuantity());
		verify(cartDao, times(1)).save(cart);
	}

	@Test
	void testDeleteCart() {
		doNothing().when(cartDao).delete(cart);

		cartService.deleteCart(cart);

		verify(cartDao, times(1)).delete(cart);
	}

	@Test
	void testDeleteCarts() {
		List<Cart> cartList = Arrays.asList(cart);
		doNothing().when(cartDao).deleteAll(cartList);

		cartService.deleteCarts(cartList);

		verify(cartDao, times(1)).deleteAll(cartList);
	}

	@Test
	void testFindByUser() {
		List<Cart> cartList = Arrays.asList(cart);
		when(cartDao.findByUser(user)).thenReturn(cartList);

		List<Cart> result = cartService.findByUser(user);

		assertEquals(1, result.size());
		assertEquals(cart, result.get(0));
		verify(cartDao, times(1)).findByUser(user);
	}

	@Test
	void testGetCartById_Found() {
		when(cartDao.findById(1)).thenReturn(Optional.of(cart));

		Cart result = cartService.getCartById(1);

		assertNotNull(result);
		assertEquals(1, result.getId());
		verify(cartDao, times(1)).findById(1);
	}

	@Test
	void testGetCartById_NotFound() {
		when(cartDao.findById(99)).thenReturn(Optional.empty());

		Cart result = cartService.getCartById(99);

		assertNull(result);
		verify(cartDao, times(1)).findById(99);
	}
}
