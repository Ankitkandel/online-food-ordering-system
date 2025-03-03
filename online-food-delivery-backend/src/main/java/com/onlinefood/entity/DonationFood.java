package com.onlinefood.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity
public class DonationFood {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	private String name;

	private String description;

	private String category;

	private int quantity;

	private String status;

	@ManyToOne
	@JoinColumn(name = "ngo_id")
	private Ngo ngo; // NGO Manager

	@ManyToOne
	@JoinColumn(name = "restaurant_id")
	private Restaurant restaurant;

}
