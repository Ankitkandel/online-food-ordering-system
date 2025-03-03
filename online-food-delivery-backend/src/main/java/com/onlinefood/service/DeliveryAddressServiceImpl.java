package com.onlinefood.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.onlinefood.dao.DeliveryAddressDao;
import com.onlinefood.entity.DeliveryAddress;

@Service
public class DeliveryAddressServiceImpl implements DeliveryAddressService {

	@Autowired
	private DeliveryAddressDao deliveryAddressDao;

	@Override
	public DeliveryAddress add(DeliveryAddress address) {
		// TODO Auto-generated method stub
		return deliveryAddressDao.save(address);
	}

	@Override
	public DeliveryAddress getById(int addressId) {
		// TODO Auto-generated method stub
		return deliveryAddressDao.findById(addressId).orElse(null);
	}

}
