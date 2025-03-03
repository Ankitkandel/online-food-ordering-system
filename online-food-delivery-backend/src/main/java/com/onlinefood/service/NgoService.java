package com.onlinefood.service;

import java.util.List;

import com.onlinefood.entity.DonationFood;
import com.onlinefood.entity.Ngo;

public interface NgoService {

	Ngo addNgo(Ngo ngo);

	Ngo getById(int ngoId);

	List<Ngo> getByStatus(String status);

}
