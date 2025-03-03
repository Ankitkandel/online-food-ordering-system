package com.onlinefood.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.onlinefood.dto.AddRestaurantRequest;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.RestaurantResponse;
import com.onlinefood.resource.RestaurantResource;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("api/restaurant")
@CrossOrigin(origins = "http://localhost:3000")
public class RestaurantController {

	@Autowired
	private RestaurantResource restaurantResourse;

	@PostMapping("add")
	@Operation(summary = "Api to add restaurant")
	public ResponseEntity<RestaurantResponse> addRestaurant(AddRestaurantRequest request) {
		return this.restaurantResourse.addRestaurant(request);
	}

	@GetMapping("/fetch/all")
	@Operation(summary = "Api to fetch all restaurants")
	public ResponseEntity<RestaurantResponse> fetchAllRestaurants() {
		return restaurantResourse.fetchAllRestaurants();
	}

	@GetMapping("/fetch/location-wise")
	@Operation(summary = "Api to fetch all restaurants")
	public ResponseEntity<RestaurantResponse> fetchRestaurantbyLocation(@RequestParam("locationId") int locationId) {
		return restaurantResourse.fetchRestaurantbyLocation(locationId);
	}

	@GetMapping("/fetch/id-wise")
	@Operation(summary = "Api to fetch restaurant by id")
	public ResponseEntity<RestaurantResponse> fetchRestaurantById(@RequestParam("restaurantId") int restaurantId) {
		return restaurantResourse.fetchRestaurantById(restaurantId);
	}

	@GetMapping("/fetch/status-wise")
	@Operation(summary = "Api to fetch all restaurants based on status")
	public ResponseEntity<RestaurantResponse> fetchRestaurantbyStatus(@RequestParam("status") String status) {
		return restaurantResourse.fetchRestaurantbyStatus(status);
	}

	@GetMapping("/update/status")
	@Operation(summary = "Api to fetch all restaurants based on status")
	public ResponseEntity<RestaurantResponse> updateRestaurantStatusByRestaurant(
			@RequestParam("restaurantId") int restaurantId, @RequestParam("status") String status) {
		return restaurantResourse.updateRestaurantStatusByRestaurant(restaurantId, status);
	}

	@DeleteMapping("/delete")
	@Operation(summary = "Api to delete restaurant by ID")
	public ResponseEntity<CommonApiResponse> deleteRestaurantById(@RequestParam("restaurantId") int restaurantId) {
		return restaurantResourse.deleteRestaurantById(restaurantId);
	}

}
