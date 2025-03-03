package com.onlinefood.service;

import com.onlinefood.entity.DeliveryAddress;

public interface DeliveryAddressService {

	DeliveryAddress add(DeliveryAddress address);
	
	DeliveryAddress getById(int addressId);
	
}
