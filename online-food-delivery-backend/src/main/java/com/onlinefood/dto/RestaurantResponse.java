package com.onlinefood.dto;

import java.util.ArrayList;
import java.util.List;

import com.onlinefood.entity.Restaurant;

import lombok.Data;

@Data
public class RestaurantResponse extends CommonApiResponse {

	private List<Restaurant> restaurants = new ArrayList<>();

}
