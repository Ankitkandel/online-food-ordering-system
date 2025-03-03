package com.onlinefood.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.onlinefood.entity.Location;
import com.onlinefood.entity.Restaurant;

@Repository
public interface RestaurantDao extends JpaRepository<Restaurant, Integer> {

	List<Restaurant> findByLocationAndStatus(Location location, String status);

	List<Restaurant> findByStatus(String status);

}
