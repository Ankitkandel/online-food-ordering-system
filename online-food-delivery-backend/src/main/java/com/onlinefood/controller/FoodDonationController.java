package com.onlinefood.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.onlinefood.dto.AddDonationFoodRequest;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.DonationFoodResponse;
import com.onlinefood.resource.DonationFoodResource;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("api/restaurant/donation/food")
@CrossOrigin(origins = "http://localhost:3000")
public class FoodDonationController {

	@Autowired
	private DonationFoodResource donationFoodResource;

	@PostMapping("add")
	@Operation(summary = "Api to add restaurant donation food")
	public ResponseEntity<CommonApiResponse> addFood(@RequestBody AddDonationFoodRequest request) {
		return this.donationFoodResource.addFood(request);
	}

	@GetMapping("fetch")
	@Operation(summary = "Api to fetch restaurant donation foods")
	public ResponseEntity<DonationFoodResponse> getFoodsByRestaurant(@RequestParam("restaurantId") int restaurantId,
			@RequestParam("status") String status) {
		return this.donationFoodResource.getFoodsByRestaurant(restaurantId, status);
	}

	@GetMapping("fetch/all")
	@Operation(summary = "Api to fetch all restaurant donation foods")
	public ResponseEntity<DonationFoodResponse> getAllRestaurantDonationFoods() {
		return this.donationFoodResource.getAllRestaurantDonationFoods();
	}

	@GetMapping("fetch/location-wise")
	@Operation(summary = "Api to fetch all restaurant donation foods by location")
	public ResponseEntity<DonationFoodResponse> getAllDonationFoodByLocation(
			@RequestParam("locationId") int locationId) {
		return this.donationFoodResource.getAllDonationFoodByLocation(locationId);
	}

	@GetMapping("fetch/ngo-wise")
	@Operation(summary = "Api to fetch all restaurant donation foods by ngo")
	public ResponseEntity<DonationFoodResponse> getDonationFoodsByNGO(@RequestParam("ngoId") int ngoId) {
		return this.donationFoodResource.getDonationFoodsByNGO(ngoId);
	}

	@GetMapping("update/status")
	@Operation(summary = "Api to update donated food status")
	public ResponseEntity<DonationFoodResponse> updateDonation(@RequestParam("donationFoodId") int donationFoodId,
			@RequestParam("ngoId") int ngoId) {
		return this.donationFoodResource.updateDonation(donationFoodId, ngoId);
	}

}
