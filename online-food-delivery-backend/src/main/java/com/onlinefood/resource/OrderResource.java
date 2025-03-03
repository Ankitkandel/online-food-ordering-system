package com.onlinefood.resource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.OrderDetailResponse;
import com.onlinefood.dto.OrderResponseDto;
import com.onlinefood.dto.OrderedFoodDetail;
import com.onlinefood.dto.UpdateDeliveryStatusRequest;
import com.onlinefood.entity.Cart;
import com.onlinefood.entity.DeliveryAddress;
import com.onlinefood.entity.Orders;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.exception.OrderSaveFailedException;
import com.onlinefood.service.CartService;
import com.onlinefood.service.DeliveryAddressService;
import com.onlinefood.service.OrderService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants.DeliveryStatus;
import com.onlinefood.utility.Constants.DeliveryTime;
import com.onlinefood.utility.DateTimeUtils;
import com.onlinefood.utility.Helper;

import jakarta.transaction.Transactional;

@Component
@Transactional
public class OrderResource {

	private final Logger LOG = LoggerFactory.getLogger(CartResource.class);

	@Autowired
	private CartService cartService;

	@Autowired
	private UserService userService;

	@Autowired
	private OrderService orderService;

	@Autowired
	private DeliveryAddressService deliveryAddressService;

	@Autowired
	private RestaurantService restaurantService;

	public ResponseEntity<CommonApiResponse> orderFoodsFromCart(int userId, int deliveryAddressId) {

		LOG.info("Request received for ordering the foods from the Cart");

		CommonApiResponse response = new CommonApiResponse();

		if (userId == 0) {
			response.setResponseMessage("user id missing");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (deliveryAddressId == 0) {
			response.setResponseMessage("Please select delivery address!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User user = this.userService.getUserById(userId);

		if (user == null) {
			response.setResponseMessage("User not found");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		DeliveryAddress deliveryAddress = this.deliveryAddressService.getById(deliveryAddressId);

		if (deliveryAddress == null) {
			response.setResponseMessage("Delivery Address not found");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		BigDecimal amountToPay = BigDecimal.ZERO;

		List<Cart> carts = this.cartService.findByUser(user);

		if (CollectionUtils.isEmpty(carts)) {
			response.setResponseMessage("No foods found in Cart");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		amountToPay = carts.stream().map(c -> new BigDecimal(c.getQuantity()).multiply(c.getFood().getPrice()))
				.reduce(BigDecimal.ZERO, (amount1, amount2) -> amount1.add(amount2));

		if (user.getWalletAmount().compareTo(amountToPay) < 0) {
			response.setResponseMessage("Insufficent fund in your wallet!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		String orderTime = String
				.valueOf(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

		// Create a map to group cart items by seller
		Map<Restaurant, List<Cart>> cartItemsBySeller = new HashMap<>();

		for (Cart cart : carts) {
			Restaurant restaurant = cart.getFood().getRestaurant();

			// Check if the map already has an entry for the restaurant
			cartItemsBySeller.putIfAbsent(restaurant, new ArrayList<>());

			// Add the current cart item to the restaurant's list in the map
			cartItemsBySeller.get(restaurant).add(cart);
		}

		user.setWalletAmount(user.getWalletAmount().subtract(amountToPay));

		User updatedUser = this.userService.updateUser(user);

		// Generate orders for each seller
		List<Orders> orders = new ArrayList<>();

		for (Map.Entry<Restaurant, List<Cart>> entry : cartItemsBySeller.entrySet()) {

			Restaurant restaurant = entry.getKey();

			User manager = restaurant.getManager();

			List<Cart> sellerCartItems = entry.getValue();

			BigDecimal amountToPayToRestaurant = BigDecimal.ZERO;

			amountToPayToRestaurant = sellerCartItems.stream()
					.map(c -> new BigDecimal(c.getQuantity()).multiply(c.getFood().getPrice()))
					.reduce(BigDecimal.ZERO, (amount1, amount2) -> amount1.add(amount2));

			manager.setWalletAmount(manager.getWalletAmount().add(amountToPayToRestaurant));

			this.userService.updateUser(manager);

			// Generate a unique order ID for each seller
			String orderId = Helper.generateOrderId();

			for (Cart cart : sellerCartItems) {

				Orders order = new Orders();
				order.setOrderId(orderId);
				order.setUser(user);
				order.setOrderTime(orderTime);
				order.setQuantity(cart.getQuantity());
				order.setFood(cart.getFood());
				order.setStatus(DeliveryStatus.PENDING.value());
				order.setDeliveryStatus(DeliveryStatus.PENDING.value());
				order.setDeliveryAddress(deliveryAddress);

				orders.add(order);

			}
		}

		if (updatedUser == null) {
			response.setResponseMessage("Failed to debit the amount from Wallet!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> addedOrders = this.orderService.addOrder(orders);

		if (addedOrders == null) {
			throw new OrderSaveFailedException("Failed to Order Foods");
		}

		try {
			this.cartService.deleteCarts(carts);
		} catch (Exception e) {
			throw new OrderSaveFailedException("Failed to Order Foods");
		}

		response.setResponseMessage("Order Placed Successful, Check Status is Dashboard");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchAllOrders() {

		LOG.info("Request received for fetching all orders");

		OrderResponseDto response = new OrderResponseDto();

		List<Orders> orders = new ArrayList<>();

		orders = this.orderService.getAllOrders();

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("No orders found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
		}

		response.setOrders(orders);
		response.setResponseMessage("Orders fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchUserOrders(int userId) {

		LOG.info("Request received for fetching all orders");

		OrderResponseDto response = new OrderResponseDto();

		if (userId == 0) {
			response.setResponseMessage("User Id missing");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User user = this.userService.getUserById(userId);

		if (user == null) {
			response.setResponseMessage("User not found, failed to fetch user orders");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = new ArrayList<>();

		orders = this.orderService.getOrdersByUserAndStatusIn(user,
				Arrays.asList(DeliveryStatus.PENDING.value(), DeliveryStatus.DELIVERED.value(),
						DeliveryStatus.ON_THE_WAY.value(), DeliveryStatus.PROCESSING.value()));

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("No orders found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
		}

		response.setOrders(orders);
		response.setResponseMessage("Orders fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchRestaurantOrders(int sellerId) {

		LOG.info("Request received for fetching all seller orders");

		OrderResponseDto response = new OrderResponseDto();

		if (sellerId == 0) {
			response.setResponseMessage("Restaurant Id missing");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		Restaurant seller = this.restaurantService.getById(sellerId);

		if (seller == null) {
			response.setResponseMessage("Restaurant not found, failed to fetch restaurant orders");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = new ArrayList<>();

		orders = this.orderService.getOrdersByRestaurantAndStatusIn(seller,
				Arrays.asList(DeliveryStatus.PENDING.value(), DeliveryStatus.DELIVERED.value(),
						DeliveryStatus.ON_THE_WAY.value(), DeliveryStatus.PROCESSING.value()));

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("No orders found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
		}

		response.setOrders(orders);
		response.setResponseMessage("Orders fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchOrdersByOrderId(String orderId) {

		LOG.info("Request received for fetching all orders");

		OrderResponseDto response = new OrderResponseDto();

		if (orderId == null) {
			response.setResponseMessage("Order Id missing");
			response.setSuccess(true);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = new ArrayList<>();

		orders = this.orderService.getOrdersByOrderId(orderId);

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("No orders found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
		}

		response.setOrders(orders);
		response.setResponseMessage("Orders fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> assignDeliveryPersonForOrder(UpdateDeliveryStatusRequest request) {

		LOG.info("Request received for assigning the delivery person for order");

		OrderResponseDto response = new OrderResponseDto();

		if (request == null || request.getOrderId() == null || request.getDeliveryId() == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = this.orderService.getOrdersByOrderIdAndStatusIn(request.getOrderId(),
				Arrays.asList(DeliveryStatus.PENDING.value(), DeliveryStatus.DELIVERED.value(),
						DeliveryStatus.ON_THE_WAY.value(), DeliveryStatus.PROCESSING.value()));

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("no orders by found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User deliveryPerson = this.userService.getUserById(request.getDeliveryId());

		if (deliveryPerson == null) {
			response.setOrders(orders);
			response.setResponseMessage("Delivery Person not found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		for (Orders order : orders) {
			order.setDeliveryPerson(deliveryPerson);
			order.setDeliveryStatus(DeliveryStatus.PENDING.value());
		}

		List<Orders> updatedOrders = this.orderService.updateOrders(orders);

		if (updatedOrders == null) {
			throw new OrderSaveFailedException("Failed to assign the delivery person for the Order");
		}

		response.setOrders(updatedOrders);
		response.setResponseMessage("Orders fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> updateDeliveryStatus(UpdateDeliveryStatusRequest request) {

		LOG.info("Request received for assigning the delivery person for order");

		OrderResponseDto response = new OrderResponseDto();

		if (request == null || request.getOrderId() == null || request.getDeliveryStatus() == null
				|| request.getDeliveryTime() == null || request.getDeliveryId() == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User deliveryPerson = this.userService.getUserById(request.getDeliveryId());

		List<Orders> orders = this.orderService.getOrdersByOrderIdAndStatusIn(request.getOrderId(),
				Arrays.asList(DeliveryStatus.PENDING.value(), DeliveryStatus.DELIVERED.value(),
						DeliveryStatus.ON_THE_WAY.value(), DeliveryStatus.PROCESSING.value()));

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("no orders by found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		if (deliveryPerson == null) {
			response.setOrders(orders);
			response.setResponseMessage("Delivery Person not found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		for (Orders order : orders) {
			order.setStatus(request.getDeliveryStatus());
			order.setDeliveryDate(request.getDeliveryDate());
			order.setDeliveryTime(request.getDeliveryTime());

			if (request.getDeliveryStatus().equals(DeliveryStatus.DELIVERED.value())) {
				order.setDeliveryStatus(DeliveryStatus.DELIVERED.value());
			}
		}

		List<Orders> updatedOrders = this.orderService.updateOrders(orders);

		if (updatedOrders == null) {
			throw new OrderSaveFailedException("Failed to update Order delivery status");
		}

		response.setOrders(updatedOrders);
		response.setResponseMessage("Orders fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchDeliveryOrders(int deliveryPersonId) {

		LOG.info("Request received for fetching all delivery orders");

		OrderResponseDto response = new OrderResponseDto();

		if (deliveryPersonId == 0) {
			response.setResponseMessage("Delivery Person Id missing");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User delivery = this.userService.getUserById(deliveryPersonId);

		if (delivery == null) {
			response.setResponseMessage("Delivery Person not found, failed to delivery orders");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = new ArrayList<>();

		orders = this.orderService.getOrdersByDeliveryPersonAndStatusIn(delivery,
				Arrays.asList(DeliveryStatus.PENDING.value(), DeliveryStatus.DELIVERED.value(),
						DeliveryStatus.ON_THE_WAY.value(), DeliveryStatus.PROCESSING.value()));

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("No orders found");
			response.setSuccess(false);

			return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
		}

		response.setOrders(orders);
		response.setResponseMessage("Orders fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<OrderResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<List<String>> fetchAllDeliveryStatus() {

		List<String> deliveryStatus = new ArrayList<>();

		for (DeliveryStatus status : DeliveryStatus.values()) {
			deliveryStatus.add(status.value());
		}

		return new ResponseEntity<List<String>>(deliveryStatus, HttpStatus.OK);

	}

	public ResponseEntity<List<String>> fetchAllDeliveryTime() {
		List<String> deliveryTime = new ArrayList<>();

		for (DeliveryTime time : DeliveryTime.values()) {
			deliveryTime.add(time.value());
		}

		return new ResponseEntity<List<String>>(deliveryTime, HttpStatus.OK);
	}

	public ResponseEntity<OrderDetailResponse> fetchBillByUsingOrderId(String orderId) {

		LOG.info("Request received for fetching all orders");

		OrderDetailResponse response = new OrderDetailResponse();

		if (orderId == null) {
			response.setResponseMessage("Order Id missing");
			response.setSuccess(true);

			return new ResponseEntity<OrderDetailResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = new ArrayList<>();

		orders = this.orderService.getOrdersByOrderId(orderId);

		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("Orders not found!!!");
			response.setSuccess(true);

			return new ResponseEntity<OrderDetailResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<OrderedFoodDetail> foodOrders = orders.stream()
				.map(o -> OrderedFoodDetail.builder().item(o.getFood().getName()).quantity(o.getQuantity())
						.unitPrice(o.getFood().getPrice())
						.totalPrice(o.getFood().getPrice().multiply(new BigDecimal(o.getQuantity()))).build())
				.collect(Collectors.toList());

		BigDecimal totalBill = foodOrders.stream().map(o -> o.getTotalPrice()).reduce(BigDecimal.ZERO,
				(amount1, amount2) -> amount1.add(amount2));

		response.setOrderTime(DateTimeUtils.getProperDateTimeFormatFromEpochTime(orders.get(0).getOrderTime()));
		response.setOrderId(orderId);
		response.setTotalBill(totalBill);
		response.setOrders(foodOrders);
		response.setResponseMessage("Bill Fetched successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<OrderDetailResponse>(response, HttpStatus.OK);
	}

}
