package com.onlinefood.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class AddRestaurantRequest {

	private String name;
	
	private String description;

	private String address; // input field by restaurant manager

	private int locationId;

	private MultipartFile image;

	private String managerContact;

	private String emailId;

	private double latitude; // select from Map

	private double longitude; // select from Map

	private int managerId;

}
