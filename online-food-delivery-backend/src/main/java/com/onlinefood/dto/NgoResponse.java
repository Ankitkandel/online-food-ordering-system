package com.onlinefood.dto;

import java.util.ArrayList;
import java.util.List;

import com.onlinefood.entity.Ngo;

import lombok.Data;

@Data
public class NgoResponse extends CommonApiResponse {

	private List<Ngo> ngos = new ArrayList<>();
	
}
