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

import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.LocationResponse;
import com.onlinefood.entity.Category;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.exception.CategorySaveFailedException;
import com.onlinefood.exception.LocationSaveFailedException;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.LocationService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants.CategoryStatus;
import com.onlinefood.utility.Constants.FoodStatus;
import com.onlinefood.utility.Constants.LocationStatus;
import com.onlinefood.utility.Constants.UserRole;
import com.onlinefood.utility.Constants.UserStatus;

@Component
public class LocationResourse {

	private final Logger LOG = LoggerFactory.getLogger(LocationResourse.class);

	@Autowired
	private LocationService locationService;

	@Autowired
	private FoodService foodService;

	@Autowired
	private RestaurantService restaurantService;

	@Autowired
	private UserService userService;

	public ResponseEntity<CommonApiResponse> addLocation(Location location) {

		LOG.info("Request received for add location");

		CommonApiResponse response = new CommonApiResponse();

		if (location == null) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		location.setStatus(CategoryStatus.ACTIVE.value());

		Location savedLocation = this.locationService.addLocation(location);

		if (savedLocation == null) {
			throw new LocationSaveFailedException("Failed to add location");
		}

		response.setResponseMessage("Location Added Successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<LocationResponse> fetchAllLocation() {

		LOG.info("Request received for fetching all locations");

		LocationResponse response = new LocationResponse();

		List<Location> locations = new ArrayList<>();

		locations = this.locationService.getAllLocationsByStatus(LocationStatus.ACTIVE.value());

		if (CollectionUtils.isEmpty(locations)) {
			response.setResponseMessage("No Locations found");
			response.setSuccess(false);

			return new ResponseEntity<LocationResponse>(response, HttpStatus.OK);
		}

		response.setLocations(locations);
		response.setResponseMessage("Locations fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<LocationResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<CommonApiResponse> deleteLocation(int locationId) {

		LOG.info("Request received for deleting location");

		CommonApiResponse response = new CommonApiResponse();

		if (locationId == 0) {
			response.setResponseMessage("missing location Id");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Location location = this.locationService.getById(locationId);

		if (location == null) {
			response.setResponseMessage("location not found");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		List<Restaurant> restaurants = this.restaurantService.getByLocation(location, LocationStatus.ACTIVE.value());

		location.setStatus(CategoryStatus.DEACTIVATED.value());
		Location updatedLocation = this.locationService.addLocation(location);

		if (updatedLocation == null) {
			throw new LocationSaveFailedException("Failed to delete the location");
		}

		if (!CollectionUtils.isEmpty(restaurants)) {

			for (Restaurant restaurant : restaurants) {
				restaurant.setStatus(LocationStatus.DEACTIVATED.value());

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
			}

			List<Restaurant> udpatedRestaurants = this.restaurantService.updateAll(restaurants);

			if (CollectionUtils.isEmpty(udpatedRestaurants)) {
				throw new CategorySaveFailedException("Failed to delete the Location");
			}

		}

		response.setResponseMessage("Location Deleted Successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

}
