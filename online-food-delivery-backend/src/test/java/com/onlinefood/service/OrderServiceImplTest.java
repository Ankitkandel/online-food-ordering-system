package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.onlinefood.dao.OrdersDao;
import com.onlinefood.entity.Orders;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.utility.Constants.DeliveryStatus;

class OrderServiceImplTest {

	@InjectMocks
	private OrderServiceImpl orderService;

	@Mock
	private OrdersDao ordersDao;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testAddOrder() {
		Orders order = new Orders();
		order.setId(1);
		List<Orders> orders = List.of(order);

		when(ordersDao.saveAll(orders)).thenReturn(orders);

		List<Orders> result = orderService.addOrder(orders);

		assertEquals(1, result.size());
		assertEquals(1, result.get(0).getId());
	}

	@Test
	void testUpdateOrders() {
		Orders order = new Orders();
		order.setStatus(DeliveryStatus.DELIVERED.value());
		List<Orders> orders = List.of(order);

		when(ordersDao.saveAll(orders)).thenReturn(orders);

		List<Orders> result = orderService.updateOrders(orders);

		assertEquals(DeliveryStatus.DELIVERED.value(), result.get(0).getStatus());
	}

	@Test
	void testGetOrdersByOrderId() {
		Orders order = new Orders();
		order.setOrderId("ORD123");

		when(ordersDao.findByOrderId("ORD123")).thenReturn(List.of(order));

		List<Orders> result = orderService.getOrdersByOrderId("ORD123");

		assertEquals(1, result.size());
		assertEquals("ORD123", result.get(0).getOrderId());
	}

	@Test
	void testGetOrderByIdFound() {
		Orders order = new Orders();
		order.setId(10);

		when(ordersDao.findById(10)).thenReturn(Optional.of(order));

		Orders result = orderService.getOrderById(10);

		assertNotNull(result);
		assertEquals(10, result.getId());
	}

	@Test
	void testGetOrderByIdNotFound() {
		when(ordersDao.findById(99)).thenReturn(Optional.empty());

		Orders result = orderService.getOrderById(99);

		assertNull(result);
	}

	@Test
	void testGetOrdersByUser() {
		User user = new User();
		Orders order = new Orders();
		order.setUser(user);

		when(ordersDao.findByUser(user)).thenReturn(List.of(order));

		List<Orders> result = orderService.getOrdersByUser(user);

		assertEquals(1, result.size());
		assertEquals(user, result.get(0).getUser());
	}

	@Test
	void testUpdateOrder() {
		Orders order = new Orders();
		order.setStatus(DeliveryStatus.PROCESSING.value());

		when(ordersDao.save(order)).thenReturn(order);

		Orders result = orderService.updateOrder(order);

		assertEquals(DeliveryStatus.PROCESSING.value(), result.getStatus());
	}

	@Test
	void testGetOrdersByOrderIdAndStatusIn() {
		List<String> statuses = List.of(DeliveryStatus.DELIVERED.value());
		Orders order = new Orders();
		order.setStatus(DeliveryStatus.DELIVERED.value());

		when(ordersDao.findByOrderIdAndStatusIn("ORD456", statuses)).thenReturn(List.of(order));

		List<Orders> result = orderService.getOrdersByOrderIdAndStatusIn("ORD456", statuses);

		assertEquals(1, result.size());
		assertEquals("Delivered", result.get(0).getStatus());
	}

	@Test
	void testGetOrdersByUserAndStatusIn() {
		User user = new User();
		List<String> statuses = List.of(DeliveryStatus.ON_THE_WAY.value());

		Orders order = new Orders();
		order.setUser(user);
		order.setStatus(DeliveryStatus.ON_THE_WAY.value());

		when(ordersDao.findByUserAndStatusIn(user, statuses)).thenReturn(List.of(order));

		List<Orders> result = orderService.getOrdersByUserAndStatusIn(user, statuses);

		assertEquals(1, result.size());
		assertEquals(DeliveryStatus.ON_THE_WAY.value(), result.get(0).getStatus());
	}

	@Test
	void testGetOrdersByRestaurantAndStatusIn() {
		Restaurant restaurant = new Restaurant();
		List<String> statuses = List.of(DeliveryStatus.PENDING.value());

		Orders order = new Orders();
		order.setStatus(DeliveryStatus.PENDING.value());

		when(ordersDao.findAllOrdersByRestaurantAndStatusIn(restaurant, statuses)).thenReturn(List.of(order));

		List<Orders> result = orderService.getOrdersByRestaurantAndStatusIn(restaurant, statuses);

		assertEquals(1, result.size());
		assertEquals(DeliveryStatus.PENDING.value(), result.get(0).getStatus());
	}

	@Test
	void testGetAllOrders() {
		Orders order = new Orders();
		when(ordersDao.findAll()).thenReturn(List.of(order));

		List<Orders> result = orderService.getAllOrders();

		assertEquals(1, result.size());
	}

	@Test
	void testGetOrdersByDeliveryPersonAndStatusIn() {
		User deliveryPerson = new User();
		List<String> statuses = List.of(DeliveryStatus.DELIVERED.value());

		Orders order = new Orders();
		order.setDeliveryPerson(deliveryPerson);
		order.setStatus(DeliveryStatus.DELIVERED.value());

		when(ordersDao.findByStatusAndDeliveryPerson(statuses, deliveryPerson)).thenReturn(List.of(order));

		List<Orders> result = orderService.getOrdersByDeliveryPersonAndStatusIn(deliveryPerson, statuses);

		assertEquals(1, result.size());
		assertEquals(DeliveryStatus.DELIVERED.value(), result.get(0).getStatus());
	}
}
