package com.onlinefood.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.onlinefood.entity.DonationFood;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.Restaurant;

@Repository
public interface DonationFoodDao extends JpaRepository<DonationFood, Integer> {

	List<DonationFood> findByRestaurant(Restaurant restaurant);

	List<DonationFood> findByRestaurantAndStatus(Restaurant restaurant, String status);

	@Query("select f from DonationFood f where f.status =:status AND f.restaurant.location =:location")
	List<DonationFood> findByLocationAndStatus(@Param("location") Location location, @Param("status") String status);

	List<DonationFood> findByNgo(Ngo ngo);

}
