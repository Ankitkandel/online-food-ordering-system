package com.onlinefood.dto;

import java.util.ArrayList;
import java.util.List;

import com.onlinefood.entity.Location;

import lombok.Data;

@Data
public class LocationResponse extends CommonApiResponse {

	private List<Location> locations = new ArrayList<>();

}
