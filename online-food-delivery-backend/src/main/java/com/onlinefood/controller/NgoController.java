package com.onlinefood.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.onlinefood.dto.AddNgoRequest;
import com.onlinefood.dto.NgoResponse;
import com.onlinefood.resource.NgoResource;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("api/ngo")
@CrossOrigin(origins = "http://localhost:3000")
public class NgoController {

	@Autowired
	private NgoResource ngoResource;

	@PostMapping("add")
	@Operation(summary = "Api to add ngo")
	public ResponseEntity<NgoResponse> addRestaurant(AddNgoRequest request) {
		return this.ngoResource.addNgo(request);
	}

	@GetMapping("/fetch/all")
	@Operation(summary = "Api to fetch all ngos")
	public ResponseEntity<NgoResponse> fetchAllNGOs() {
		return ngoResource.fetchAllNGOs();
	}

	@GetMapping("/fetch/id-wise")
	@Operation(summary = "Api to fetch ngo by id")
	public ResponseEntity<NgoResponse> fetchRestaurantById(@RequestParam("ngoId") int ngoId) {
		return ngoResource.fetchNgoById(ngoId);
	}

	@GetMapping("/fetch/status-wise")
	@Operation(summary = "Api to fetch all ngos based on status")
	public ResponseEntity<NgoResponse> fetchNGOByStatus(@RequestParam("status") String status) {
		return ngoResource.fetchNGOByStatus(status);
	}

	@GetMapping("/update/status")
	@Operation(summary = "Api to fetch all ngos based on status")
	public ResponseEntity<NgoResponse> updateNGOStatus(@RequestParam("ngoId") int ngoId,
			@RequestParam("status") String status) {
		return ngoResource.updateNGOStatus(ngoId, status);
	}

	@DeleteMapping("/delete")
	@Operation(summary = "Api to delete ngo by ID")
	public ResponseEntity<NgoResponse> deleteNGOById(@RequestParam("ngoId") int ngoId) {
		return ngoResource.deleteNgoById(ngoId);
	}

}
