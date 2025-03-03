package com.onlinefood.resource;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.onlinefood.dto.AddDonationFoodRequest;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.DonationFoodResponse;
import com.onlinefood.entity.DonationFood;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.exception.FoodSaveFailedException;
import com.onlinefood.service.DonationFoodService;
import com.onlinefood.service.LocationService;
import com.onlinefood.service.NgoService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.utility.Constants.DonatedFoodStatus;

@Component
public class DonationFoodResource {

	private final Logger LOG = LoggerFactory.getLogger(DonationFoodResource.class);

	@Autowired
	private DonationFoodService donationFoodService;

	@Autowired
	private NgoService ngoService;

	@Autowired
	private RestaurantService restaurantService;

	@Autowired
	private LocationService locationService;

	public ResponseEntity<CommonApiResponse> addFood(AddDonationFoodRequest request) {

		LOG.info("request received for restaurant donation food");

		CommonApiResponse response = new CommonApiResponse();

		if (request == null || request.getRestaurantId() == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Restaurant restaurant = this.restaurantService.getById(request.getRestaurantId());

		if (restaurant == null) {
			response.setResponseMessage("restaurant not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		DonationFood food = new DonationFood();
		food.setCategory(request.getCategory());
		food.setDescription(request.getDescription());
		food.setName(request.getName());
		food.setQuantity(request.getQuantity());
		food.setRestaurant(restaurant);
		food.setStatus(DonatedFoodStatus.AVAILABLE.value());

		DonationFood savedFood = this.donationFoodService.addDonation(food);

		if (savedFood == null) {
			throw new FoodSaveFailedException("Failed to save the Donation Food");
		}

		response.setResponseMessage("Donation Food added successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<DonationFoodResponse> getFoodsByRestaurant(int restaurantId, String status) {

		LOG.info("request received for fetching the restaurant donation foods");

		DonationFoodResponse response = new DonationFoodResponse();

		if (restaurantId == 0) {
			response.setResponseMessage("Restaurant not found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Restaurant restaurant = this.restaurantService.getById(restaurantId);

		if (restaurant == null) {
			response.setResponseMessage("Restaurant not found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<DonationFood> foods = this.donationFoodService.getByRestaurantsAndStatus(restaurant, status);

		if (CollectionUtils.isEmpty(foods)) {
			response.setResponseMessage("No foods found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
		}

		response.setDonationFoods(foods);
		response.setResponseMessage("Food fetched success");
		response.setSuccess(true);

		return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<DonationFoodResponse> getAllRestaurantDonationFoods() {

		LOG.info("request received for fetching the all restaurant donation foods");

		DonationFoodResponse response = new DonationFoodResponse();

		List<DonationFood> foods = this.donationFoodService.getAll();

		if (CollectionUtils.isEmpty(foods)) {
			response.setResponseMessage("No foods found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
		}

		response.setDonationFoods(foods);
		response.setResponseMessage("Food fetched success");
		response.setSuccess(true);

		return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<DonationFoodResponse> getAllDonationFoodByLocation(int locationId) {

		LOG.info("request received for fetching the restaurant donation foods by location");

		DonationFoodResponse response = new DonationFoodResponse();

		if (locationId == 0) {
			response.setResponseMessage("location not found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Location location = locationService.getById(locationId);

		if (location == null) {
			response.setResponseMessage("Location not found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<DonationFood> foods = this.donationFoodService.getByLocationAndStatus(location,
				DonatedFoodStatus.AVAILABLE.value());

		if (CollectionUtils.isEmpty(foods)) {
			response.setResponseMessage("No foods found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
		}

		response.setDonationFoods(foods);
		response.setResponseMessage("Food fetched success");
		response.setSuccess(true);

		return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<DonationFoodResponse> getDonationFoodsByNGO(int ngoId) {

		LOG.info("request received for fetching the restaurant donation foods by location");

		DonationFoodResponse response = new DonationFoodResponse();

		if (ngoId == 0) {
			response.setResponseMessage("ngo not found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Ngo ngo = ngoService.getById(ngoId);

		if (ngo == null) {
			response.setResponseMessage("ngo not found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<DonationFood> foods = this.donationFoodService.getByngo(ngo);

		if (CollectionUtils.isEmpty(foods)) {
			response.setResponseMessage("No foods found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
		}

		response.setDonationFoods(foods);
		response.setResponseMessage("Food fetched success");
		response.setSuccess(true);

		return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<DonationFoodResponse> updateDonation(int donationFoodId, int ngoId) {

		LOG.info("request received for updating the food status");

		DonationFoodResponse response = new DonationFoodResponse();

		if (ngoId == 0 || donationFoodId == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		DonationFood food = this.donationFoodService.getById(donationFoodId);

		if (food == null) {
			response.setResponseMessage("Food not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (food.getStatus().equals(DonatedFoodStatus.COLLECTED.value())) {
			response.setResponseMessage("Donated Food already collected by other NGO");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Ngo ngo = ngoService.getById(ngoId);

		if (ngo == null) {
			response.setResponseMessage("ngo not found");
			response.setSuccess(false);

			return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.BAD_REQUEST);
		}

		food.setNgo(ngo);
		food.setStatus(DonatedFoodStatus.COLLECTED.value());
		this.donationFoodService.addDonation(food);

		response.setResponseMessage("Donation Food Status updated successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<DonationFoodResponse>(response, HttpStatus.OK);
	}

}
