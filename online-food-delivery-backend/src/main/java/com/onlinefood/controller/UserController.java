package com.onlinefood.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.PayPalExecutePaymentRequest;
import com.onlinefood.dto.PayPalRedirecyResponse;
import com.onlinefood.dto.RegisterUserRequestDto;
import com.onlinefood.dto.UserLoginRequest;
import com.onlinefood.dto.UserLoginResponse;
import com.onlinefood.dto.UserResponseDto;
import com.onlinefood.dto.UserStatusUpdateRequestDto;
import com.onlinefood.entity.DeliveryAddress;
import com.onlinefood.entity.User;
import com.onlinefood.resource.UserResource;
import com.paypal.base.rest.PayPalRESTException;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("api/user")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

	@Autowired
	private UserResource userResource;

	// RegisterUserRequestDto, we will set only email, password & role from UI
	@PostMapping("/admin/register")
	@Operation(summary = "Api to register Admin")
	public ResponseEntity<CommonApiResponse> registerAdmin(@RequestBody RegisterUserRequestDto request) {
		return userResource.registerAdmin(request);
	}

	// for customer and restaurant register
	@PostMapping("register")
	@Operation(summary = "Api to register customer or restaurant user")
	public ResponseEntity<CommonApiResponse> registerUser(@RequestBody RegisterUserRequestDto request) {
		return this.userResource.registerUser(request);
	}

	@PostMapping("login")
	@Operation(summary = "Api to login any User")
	public ResponseEntity<UserLoginResponse> login(@RequestBody UserLoginRequest userLoginRequest) {
		return userResource.login(userLoginRequest);
	}

	@GetMapping("/fetch/role-wise")
	@Operation(summary = "Api to get Users By Role")
	public ResponseEntity<UserResponseDto> fetchAllUsersByRole(@RequestParam("role") String role)
			throws JsonProcessingException {
		return userResource.getUsersByRole(role);
	}

	@GetMapping("/fetch/user-id")
	@Operation(summary = "Api to get Users By Role")
	public ResponseEntity<UserResponseDto> fetchAllUsersByRole(@RequestParam("userId") int userId) {
		return userResource.getUserById(userId);
	}

	@GetMapping("/fetch/restaurant/delivery-person")
	@Operation(summary = "Api to get Delivery persons by restaurant")
	public ResponseEntity<UserResponseDto> fetchDeliveryPerson(@RequestParam("restaurantId") int restaurantId) {
		return userResource.getDeliveryPersonsByRestaurant(restaurantId);
	}

	@PutMapping("update/status")
	@Operation(summary = "Api to update the user status")
	public ResponseEntity<CommonApiResponse> updateUserStatus(@RequestBody UserStatusUpdateRequestDto request) {
		return userResource.updateUserStatus(request);
	}

	@DeleteMapping("delete/restaurant")
	@Operation(summary = "Api to update the user status")
	public ResponseEntity<CommonApiResponse> deleteRestaurant(@RequestParam("restaurantId") int restaurantManagerId) {
		return userResource.deleteRestaurant(restaurantManagerId);
	}

	@DeleteMapping("delete/restaurant/delivery-person")
	@Operation(summary = "Api to update the user status")
	public ResponseEntity<CommonApiResponse> deleteDeliveryPerson(@RequestParam("deliveryId") int deliveryId) {
		return userResource.deleteDeliveryPerson(deliveryId);
	}

	@PostMapping("/add/delivery/address")
	@Operation(summary = "Api to add the delivery address")
	public ResponseEntity<UserResponseDto> addCustomerDeliveryAddress(@RequestBody DeliveryAddress address) {
		return userResource.addCustomerDeliveryAddress(address);
	}

	@DeleteMapping("/delivery/address/delete")
	@Operation(summary = "Api to delete the delivery address")
	public ResponseEntity<UserResponseDto> deleteDeliveryAddress(@RequestParam("addressId") int addressId) {
		return userResource.getDeliveryAddress(addressId);
	}

	@PostMapping("authorize/payment")
	@Operation(summary = "Api to authorizer paypal payment")
	public ResponseEntity<PayPalRedirecyResponse> authorizePayment(@RequestBody User user) throws PayPalRESTException {
		return userResource.authorizePayment(user);
	}

	@PostMapping("execute/payment")
	@Operation(summary = "Api to execute the paypal payment")
	public ResponseEntity<CommonApiResponse> executePayment(@RequestBody PayPalExecutePaymentRequest request)
			throws PayPalRESTException {
		return userResource.executePayment(request);
	}

}
