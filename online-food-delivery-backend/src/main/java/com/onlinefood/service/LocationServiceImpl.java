package com.onlinefood.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.onlinefood.dao.LocationDao;
import com.onlinefood.entity.Location;

@Service
public class LocationServiceImpl implements LocationService {

	@Autowired
	private LocationDao locationDao;

	@Override
	public Location addLocation(Location location) {
		// TODO Auto-generated method stub
		return locationDao.save(location);
	}

	@Override
	public Location getById(int locationId) {
		// TODO Auto-generated method stub
		return locationDao.findById(locationId).orElse(null);
	}

	@Override
	public List<Location> getAllLocationsByStatus(String status) {
		// TODO Auto-generated method stub
		return locationDao.findByStatus(status);
	}

}
