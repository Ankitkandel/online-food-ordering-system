package com.onlinefood.resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.onlinefood.dto.AddRestaurantRequest;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.RestaurantResponse;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.LocationService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.service.StorageService;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants.FoodStatus;
import com.onlinefood.utility.Constants.LocationStatus;
import com.onlinefood.utility.Constants.UserRole;
import com.onlinefood.utility.Constants.UserStatus;

@Component
public class RestaurantResource {

	private final Logger LOG = LoggerFactory.getLogger(RestaurantResource.class);

	@Autowired
	private UserService userService;

	@Autowired
	private RestaurantService restaurantService;

	@Autowired
	private LocationService locationService;

	@Autowired
	private StorageService storageService;

	@Autowired
	private FoodService foodService;

	public ResponseEntity<RestaurantResponse> addRestaurant(AddRestaurantRequest request) {

		LOG.info("request received for Food add");

		RestaurantResponse response = new RestaurantResponse();

		if (request == null || request.getLocationId() == 0 || request.getImage() == null) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Location location = this.locationService.getById(request.getLocationId());

		if (location == null) {
			response.setResponseMessage("location is missing");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User manager = this.userService.getUserById(request.getManagerId());

		if (manager == null) {
			response.setResponseMessage("location is missing");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		String restaurantImage = storageService.store(request.getImage());

		Restaurant restaurant = new Restaurant();
		restaurant.setName(request.getName());
		restaurant.setAddress(request.getAddress());
		restaurant.setEmailId(request.getEmailId());
		restaurant.setImage(restaurantImage);
		restaurant.setLongitude(request.getLongitude());
		restaurant.setLatitude(request.getLatitude());
		restaurant.setLocation(location);
		restaurant.setManager(manager);
		restaurant.setStatus(LocationStatus.PENDING.value());
		restaurant.setManagerContact(request.getManagerContact());
		restaurant.setDescription(request.getDescription());

		Restaurant savedRestaurant = this.restaurantService.addRestaurant(restaurant);

		if (savedRestaurant == null) {
			response.setResponseMessage("Failed to save the Restaurant!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		manager.setRestaurant(savedRestaurant);
		this.userService.updateUser(manager);

		response.setRestaurants(Arrays.asList(savedRestaurant));
		response.setResponseMessage("Restaurant Details saved successful");
		response.setSuccess(true);

		return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<RestaurantResponse> fetchAllRestaurants() {

		LOG.info("Request received for fetching all restaurants");

		RestaurantResponse response = new RestaurantResponse();

		List<Restaurant> restaurants = new ArrayList<>();

		restaurants = this.restaurantService.getByStatus(LocationStatus.ACTIVE.value());

		if (CollectionUtils.isEmpty(restaurants)) {
			response.setResponseMessage("No Restaurants found");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
		}

		response.setRestaurants(restaurants);
		response.setResponseMessage("Restaurants fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<RestaurantResponse> fetchRestaurantbyLocation(int locationId) {

		LOG.info("Request received for fetching all restaurants by location");

		RestaurantResponse response = new RestaurantResponse();

		if (locationId == 0) {
			response.setResponseMessage("Missing Location id!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Location location = this.locationService.getById(locationId);

		if (location == null) {
			response.setResponseMessage("location not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<Restaurant> restaurants = new ArrayList<>();

		restaurants = this.restaurantService.getByLocation(location, LocationStatus.ACTIVE.value());

		if (CollectionUtils.isEmpty(restaurants)) {
			response.setResponseMessage("No Restaurants found");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
		}

		response.setRestaurants(restaurants);
		response.setResponseMessage("Restaurants fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<RestaurantResponse> fetchRestaurantById(int restaurantId) {

		LOG.info("Request received for fetching restaurant by Id");

		RestaurantResponse response = new RestaurantResponse();

		if (restaurantId == 0) {
			response.setResponseMessage("Missing restaurant id!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Restaurant restaurant = this.restaurantService.getById(restaurantId);

		if (restaurant == null) {
			response.setResponseMessage("restaurant not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		response.setRestaurants(Arrays.asList(restaurant));
		response.setResponseMessage("Restaurants fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<RestaurantResponse> fetchRestaurantbyStatus(String status) {

		LOG.info("Request received for fetching restaurant by status");

		RestaurantResponse response = new RestaurantResponse();

		if (status == null) {
			response.setResponseMessage("Missing status input!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<Restaurant> restaurants = this.restaurantService.getByStatus(status);

		if (CollectionUtils.isEmpty(restaurants)) {
			response.setResponseMessage("No Restaurants found");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
		}

		response.setRestaurants(restaurants);
		response.setResponseMessage("Restaurants fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<RestaurantResponse> updateRestaurantStatusByRestaurant(int restaurantId, String status) {

		LOG.info("Request received for updating the restaurant status by Id");

		RestaurantResponse response = new RestaurantResponse();

		if (restaurantId == 0 || status == null) {
			response.setResponseMessage("Missing input!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Restaurant restaurant = this.restaurantService.getById(restaurantId);

		if (restaurant == null) {
			response.setResponseMessage("restaurant not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		restaurant.setStatus(status);

		Restaurant updatedRestaurant = this.restaurantService.addRestaurant(restaurant);

		if (updatedRestaurant == null) {
			response.setResponseMessage("Failed to update the restaurant!!!");
			response.setSuccess(false);

			return new ResponseEntity<RestaurantResponse>(response, HttpStatus.BAD_REQUEST);
		}

		response.setRestaurants(Arrays.asList(restaurant));
		response.setResponseMessage("Restaurant Status updated successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<RestaurantResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<CommonApiResponse> deleteRestaurantById(int restaurantId) {

		LOG.info("Request received for deleting the restaurant by ID");

		RestaurantResponse response = new RestaurantResponse();

		if (restaurantId == 0) {
			response.setResponseMessage("Missing input!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Restaurant restaurant = this.restaurantService.getById(restaurantId);

		if (restaurant == null) {
			response.setResponseMessage("restaurant not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		restaurant.setStatus(LocationStatus.DEACTIVATED.value());

		Restaurant updatedRestaurant = this.restaurantService.addRestaurant(restaurant);

		if (updatedRestaurant == null) {
			response.setResponseMessage("Failed to delete the restaurant!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<User> deliveryPersons = userService.getUserByRestaurantAndRoleAndStatusIn(restaurant,
				UserRole.ROLE_DELIVERY.value(), Arrays.asList(LocationStatus.ACTIVE.value()));

		if (!CollectionUtils.isEmpty(deliveryPersons)) {
			for (User deliveryPerson : deliveryPersons) {
				deliveryPerson.setStatus(UserStatus.DEACTIVATED.value());
			}

			userService.updateAllUser(deliveryPersons);
		}

		List<Food> foods = this.foodService.getAllFoodByRestaurantAndStatusIn(restaurant,
				Arrays.asList(FoodStatus.ACTIVE.value()));

		if (!CollectionUtils.isEmpty(foods)) {
			for (Food food : foods) {
				food.setStatus(FoodStatus.DEACTIVATED.value());
			}

			foodService.updateAllFood(foods);
		}

		response.setRestaurants(Arrays.asList(restaurant));
		response.setResponseMessage("Restaurant deleted successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);
	}

}
