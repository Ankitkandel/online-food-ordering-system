package com.onlinefood.service;

import java.util.List;

import com.onlinefood.entity.Location;

public interface LocationService {

	Location addLocation(Location location);

	Location getById(int locationId);

	List<Location> getAllLocationsByStatus(String status);

}
