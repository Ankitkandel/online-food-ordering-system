package com.onlinefood.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class AddNgoRequest {

	private String name;

	private String description;

	private String address; // input field by restaurant manager

	private int locationId;

	private MultipartFile image;

	private String ngoContact;

	private String emailId;

	private double latitude; // select from Map

	private double longitude; // select from Map

	private int ngoId;

}
