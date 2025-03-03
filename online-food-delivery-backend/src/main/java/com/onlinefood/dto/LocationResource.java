package com.onlinefood.dto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.onlinefood.service.LocationService;

@Component
public class LocationResource {

	@Autowired
	private LocationService locationService;
	
	

}
