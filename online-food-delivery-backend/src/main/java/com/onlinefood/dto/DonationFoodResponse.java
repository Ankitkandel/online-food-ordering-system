package com.onlinefood.dto;

import java.util.ArrayList;
import java.util.List;

import com.onlinefood.entity.DonationFood;

import lombok.Data;

@Data
public class DonationFoodResponse extends CommonApiResponse {

	private List<DonationFood> donationFoods = new ArrayList<>();

}
