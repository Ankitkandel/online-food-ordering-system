package com.onlinefood.resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.onlinefood.dto.AddNgoRequest;
import com.onlinefood.dto.NgoResponse;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.User;
import com.onlinefood.service.LocationService;
import com.onlinefood.service.NgoService;
import com.onlinefood.service.StorageService;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants.LocationStatus;

@Component
public class NgoResource {

	private final Logger LOG = LoggerFactory.getLogger(NgoResource.class);

	@Autowired
	private UserService userService;

	@Autowired
	private LocationService locationService;

	@Autowired
	private StorageService storageService;

	@Autowired
	private NgoService ngoService;

	public ResponseEntity<NgoResponse> addNgo(AddNgoRequest request) {

		LOG.info("request received for ngo add");

		NgoResponse response = new NgoResponse();

		if (request == null || request.getLocationId() == 0 || request.getImage() == null) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Location location = this.locationService.getById(request.getLocationId());

		if (location == null) {
			response.setResponseMessage("location is missing");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User manager = this.userService.getUserById(request.getNgoId());

		if (manager == null) {
			response.setResponseMessage("nog manager is missing");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		String ngoImage = storageService.store(request.getImage());

		Ngo ngo = new Ngo();
		ngo.setName(request.getName());
		ngo.setAddress(request.getAddress());
		ngo.setEmailId(request.getEmailId());
		ngo.setImage(ngoImage);
		ngo.setLongitude(request.getLongitude());
		ngo.setLatitude(request.getLatitude());
		ngo.setLocation(location);
		ngo.setNgo_manager(manager);
		ngo.setStatus(LocationStatus.PENDING.value());
		ngo.setNgoContact(request.getNgoContact());
		ngo.setDescription(request.getDescription());

		Ngo savedNgo = this.ngoService.addNgo(ngo);

		if (savedNgo == null) {
			response.setResponseMessage("Failed to save the NGO!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		manager.setNgo(savedNgo);
		this.userService.updateUser(manager);

		response.setNgos(Arrays.asList(savedNgo));
		response.setResponseMessage("NGO Details saved successful");
		response.setSuccess(true);

		return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<NgoResponse> fetchAllNGOs() {

		LOG.info("Request received for fetching all NGOs");

		NgoResponse response = new NgoResponse();

		List<Ngo> ngos = new ArrayList<>();

		ngos = this.ngoService.getByStatus(LocationStatus.ACTIVE.value());

		if (CollectionUtils.isEmpty(ngos)) {
			response.setResponseMessage("No NGOs found");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);
		}

		response.setNgos(ngos);
		response.setResponseMessage("NGOs fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<NgoResponse> fetchNgoById(int ngoId) {

		LOG.info("Request received for fetching ngo by Id");

		NgoResponse response = new NgoResponse();

		if (ngoId == 0) {
			response.setResponseMessage("Missing ngo id!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Ngo ngo = this.ngoService.getById(ngoId);

		if (ngo == null) {
			response.setResponseMessage("ngo not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		response.setNgos(Arrays.asList(ngo));
		response.setResponseMessage("NGO fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<NgoResponse> updateNGOStatus(int ngoId, String status) {

		LOG.info("Request received for updating the restaurant status by Id");

		NgoResponse response = new NgoResponse();

		if (ngoId == 0 || status == null) {
			response.setResponseMessage("Missing input!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Ngo ngo = this.ngoService.getById(ngoId);

		if (ngo == null) {
			response.setResponseMessage("ngo not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		ngo.setStatus(status);

		Ngo updatedNgo = this.ngoService.addNgo(ngo);

		if (updatedNgo == null) {
			response.setResponseMessage("Failed to update the ngo!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		response.setNgos(Arrays.asList(updatedNgo));
		response.setResponseMessage("Ngo Status updated successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<NgoResponse> deleteNgoById(int ngoId) {

		LOG.info("Request received for deleting the restaurant by ID");

		NgoResponse response = new NgoResponse();

		if (ngoId == 0) {
			response.setResponseMessage("Missing input!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Ngo ngo = this.ngoService.getById(ngoId);

		if (ngo == null) {
			response.setResponseMessage("ngo not found!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		ngo.setStatus(LocationStatus.DEACTIVATED.value());

		Ngo updatedNgo = this.ngoService.addNgo(ngo);

		if (updatedNgo == null) {
			response.setResponseMessage("Failed to delete the ngo!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}
		response.setNgos(Arrays.asList(updatedNgo));
		response.setResponseMessage("NGO deleted successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<NgoResponse> fetchNGOByStatus(String status) {

		LOG.info("Request received for fetching ngos by status");

		NgoResponse response = new NgoResponse();

		if (status == null) {
			response.setResponseMessage("Missing status input!!!");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.BAD_REQUEST);
		}

		List<Ngo> ngos = this.ngoService.getByStatus(status);

		if (CollectionUtils.isEmpty(ngos)) {
			response.setResponseMessage("No NGOs found");
			response.setSuccess(false);

			return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);
		}

		response.setNgos(ngos);
		response.setResponseMessage("NGOs fetched successful");
		response.setSuccess(true);

		return new ResponseEntity<NgoResponse>(response, HttpStatus.OK);
	}

}
