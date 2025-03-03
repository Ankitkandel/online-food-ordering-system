package com.onlinefood.service;

import java.util.List;

import com.onlinefood.entity.DonationFood;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.Restaurant;

public interface DonationFoodService {

	DonationFood addDonation(DonationFood donationFood);

	DonationFood getById(int id);

	List<DonationFood> getByRestaurants(Restaurant restaurant);

	List<DonationFood> getByRestaurantsAndStatus(Restaurant restaurant, String status);

	List<DonationFood> getAll();

	List<DonationFood> getByLocationAndStatus(Location location, String status);

	List<DonationFood> getByngo(Ngo ngo);

}
