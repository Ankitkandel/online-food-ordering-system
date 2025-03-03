package com.onlinefood.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.onlinefood.dao.RestaurantDao;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Restaurant;

@Service
public class RestaurantServiceImpl implements RestaurantService {

	@Autowired
	private RestaurantDao restaurantDao;

	@Override
	public Restaurant addRestaurant(Restaurant restaurant) {
		// TODO Auto-generated method stub
		return restaurantDao.save(restaurant);
	}

	@Override
	public List<Restaurant> getByLocation(Location location, String status) {
		// TODO Auto-generated method stub
		return restaurantDao.findByLocationAndStatus(location, status);
	}

	@Override
	public Restaurant getById(int restaurantId) {
		// TODO Auto-generated method stub
		return restaurantDao.findById(restaurantId).orElse(null);
	}

	@Override
	public List<Restaurant> updateAll(List<Restaurant> restaurants) {
		// TODO Auto-generated method stub
		return restaurantDao.saveAll(restaurants);
	}

	@Override
	public List<Restaurant> getByStatus(String status) {
		// TODO Auto-generated method stub
		return restaurantDao.findByStatus(status);
	}

}
