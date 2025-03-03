package com.onlinefood.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.onlinefood.dao.DonationFoodDao;
import com.onlinefood.entity.DonationFood;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.Restaurant;

@Service
public class DonationFoodServiceImpl implements DonationFoodService {

	@Autowired
	private DonationFoodDao donationFoodDao;

	@Override
	public DonationFood addDonation(DonationFood donationFood) {
		// TODO Auto-generated method stub
		return donationFoodDao.save(donationFood);
	}

	@Override
	public DonationFood getById(int id) {
		// TODO Auto-generated method stub
		return donationFoodDao.findById(id).orElse(null);
	}

	@Override
	public List<DonationFood> getByRestaurants(Restaurant restaurant) {
		// TODO Auto-generated method stub
		return donationFoodDao.findByRestaurant(restaurant);
	}

	@Override
	public List<DonationFood> getByRestaurantsAndStatus(Restaurant restaurant, String status) {
		// TODO Auto-generated method stub
		return donationFoodDao.findByRestaurantAndStatus(restaurant, status);
	}

	@Override
	public List<DonationFood> getAll() {
		// TODO Auto-generated method stub
		return donationFoodDao.findAll();
	}

	@Override
	public List<DonationFood> getByLocationAndStatus(Location location, String status) {
		// TODO Auto-generated method stub
		return donationFoodDao.findByLocationAndStatus(location, status);
	}

	@Override
	public List<DonationFood> getByngo(Ngo ngo) {
		// TODO Auto-generated method stub
		return donationFoodDao.findByNgo(ngo);
	}

}
