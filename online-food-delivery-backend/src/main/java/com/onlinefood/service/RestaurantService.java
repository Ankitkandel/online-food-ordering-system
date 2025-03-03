package com.onlinefood.service;

import java.util.List;

import com.onlinefood.entity.Location;
import com.onlinefood.entity.Restaurant;

public interface RestaurantService {

	Restaurant addRestaurant(Restaurant restaurant);

	List<Restaurant> getByLocation(Location location, String status);

	Restaurant getById(int restaurantId);

	List<Restaurant> updateAll(List<Restaurant> restaurants);

	List<Restaurant> getByStatus(String status);

}
