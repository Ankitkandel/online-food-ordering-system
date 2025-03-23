package com.onlinefood.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.onlinefood.dto.CartRequestDto;
import com.onlinefood.dto.CartResponseDto;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.entity.Cart;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.User;
import com.onlinefood.service.CartService;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.UserService;

public class CartResourceTest {

	@InjectMocks
	private CartResource cartResource;

	@Mock
	private CartService cartService;

	@Mock
	private UserService userService;

	@Mock
	private FoodService foodService;

	private User mockUser;
	private Food mockFood;
	private Cart mockCart;

	@BeforeEach
	public void setup() {
		MockitoAnnotations.openMocks(this);

		mockUser = new User();
		mockUser.setId(1);
		mockUser.setFirstName("Test User");

		mockFood = new Food();
		mockFood.setId(1);
		mockFood.setPrice(BigDecimal.valueOf(100));
		mockFood.setName("Pizza");

		mockCart = new Cart();
		mockCart.setId(1);
		mockCart.setUser(mockUser);
		mockCart.setFood(mockFood);
		mockCart.setQuantity(2);
		mockCart.setAddedTime(
				String.valueOf(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()));
	}

	@Test
	public void testAddToCart_Success() {
		CartRequestDto request = new CartRequestDto();
		request.setUserId(1);
		request.setFoodId(1);
		request.setQuantity(2);

		when(userService.getUserById(1)).thenReturn(mockUser);
		when(foodService.getFoodById(1)).thenReturn(mockFood);
		when(cartService.updateCart(any(Cart.class))).thenReturn(mockCart);

		ResponseEntity<CommonApiResponse> response = cartResource.addToCart(request);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
	}

	@Test
	public void testAddToCart_MissingInput() {
		CartRequestDto request = new CartRequestDto(); // empty

		ResponseEntity<CommonApiResponse> response = cartResource.addToCart(request);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}

	@Test
	public void testAddToCart_UserNotFound() {
		CartRequestDto request = new CartRequestDto();
		request.setUserId(1);
		request.setFoodId(1);
		request.setQuantity(2);

		when(userService.getUserById(1)).thenReturn(null);

		ResponseEntity<CommonApiResponse> response = cartResource.addToCart(request);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}

	@Test
	public void testUpdateCart_Success() {
		CartRequestDto request = new CartRequestDto();
		request.setId(1);
		request.setUserId(1);
		request.setQuantity(3);

		when(userService.getUserById(1)).thenReturn(mockUser);
		when(cartService.getCartById(1)).thenReturn(mockCart);
		when(cartService.updateCart(any(Cart.class))).thenReturn(mockCart);

		ResponseEntity<CartResponseDto> response = cartResource.updateCart(request);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
	}

	@Test
	public void testUpdateCart_DeleteWhenQuantityZero() {
		CartRequestDto request = new CartRequestDto();
		request.setId(1);
		request.setUserId(1);
		request.setQuantity(0);

		when(userService.getUserById(1)).thenReturn(mockUser);
		when(cartService.getCartById(1)).thenReturn(mockCart);

		ResponseEntity<CartResponseDto> response = cartResource.updateCart(request);

		verify(cartService, times(1)).deleteCart(mockCart);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	public void testDeleteCart_Success() {
		CartRequestDto request = new CartRequestDto();
		request.setId(1);
		request.setUserId(1);

		when(userService.getUserById(1)).thenReturn(mockUser);
		when(cartService.getCartById(1)).thenReturn(mockCart);

		ResponseEntity<CartResponseDto> response = cartResource.deleteCart(request);

		verify(cartService, times(1)).deleteCart(mockCart);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
	}

	@Test
	public void testDeleteCart_CartNotFound() {
		CartRequestDto request = new CartRequestDto();
		request.setId(1);
		request.setUserId(1);

		when(userService.getUserById(1)).thenReturn(mockUser);
		when(cartService.getCartById(1)).thenReturn(null);

		ResponseEntity<CartResponseDto> response = cartResource.deleteCart(request);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}

	@Test
	public void testFetchUserCartDetails_Success() {
		List<Cart> cartList = Arrays.asList(mockCart, mockCart);

		when(userService.getUserById(1)).thenReturn(mockUser);
		when(cartService.findByUser(mockUser)).thenReturn(cartList);

		ResponseEntity<CartResponseDto> response = cartResource.fetchUserCartDetails(1);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(BigDecimal.valueOf(400), response.getBody().getTotalCartAmount()); // 2 carts × 2 qty × 100 each
	}

	@Test
	public void testFetchUserCartDetails_UserNotFound() {
		when(userService.getUserById(1)).thenReturn(null);

		ResponseEntity<CartResponseDto> response = cartResource.fetchUserCartDetails(1);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}

	@Test
	public void testFetchUserCartDetails_EmptyCart() {
		when(userService.getUserById(1)).thenReturn(mockUser);
		when(cartService.findByUser(mockUser)).thenReturn(null);

		ResponseEntity<CartResponseDto> response = cartResource.fetchUserCartDetails(1);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}
}
