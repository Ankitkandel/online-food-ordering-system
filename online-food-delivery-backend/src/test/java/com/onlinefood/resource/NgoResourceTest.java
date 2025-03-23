package com.onlinefood.resource;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.HttpStatus.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import com.onlinefood.dto.AddNgoRequest;
import com.onlinefood.dto.NgoResponse;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.User;
import com.onlinefood.service.*;

class NgoResourceTest {

	@InjectMocks
	private NgoResource ngoResource;

	@Mock
	private UserService userService;

	@Mock
	private LocationService locationService;

	@Mock
	private StorageService storageService;

	@Mock
	private NgoService ngoService;

	@BeforeEach
	void setup() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testAddNgo_Success() {
		AddNgoRequest request = new AddNgoRequest();
		request.setLocationId(1);
		request.setNgoId(2);
		request.setName("Helping Hands");
		request.setAddress("Some Street");
		request.setEmailId("ngo@example.com");
		request.setLatitude(12.34);
		request.setLongitude(56.78);
		request.setNgoContact("9876543210");
		request.setDescription("A good NGO");

		MockMultipartFile image = new MockMultipartFile("image", "ngo.jpg", "image/jpeg", "fake-image".getBytes());
		request.setImage(image);

		Location location = new Location();
		User user = new User();
		Ngo ngo = new Ngo();

		when(locationService.getById(1)).thenReturn(location);
		when(userService.getUserById(2)).thenReturn(user);
		when(storageService.store(image)).thenReturn("ngo.jpg");
		when(ngoService.addNgo(any(Ngo.class))).thenReturn(ngo);

		ResponseEntity<NgoResponse> response = ngoResource.addNgo(request);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getNgos().size());
	}

	@Test
	void testAddNgo_MissingLocation() {
		AddNgoRequest request = new AddNgoRequest();
		request.setLocationId(99);
		request.setImage(new MockMultipartFile("image", "ngo.jpg", "image/jpeg", "abc".getBytes()));

		when(locationService.getById(99)).thenReturn(null);

		ResponseEntity<NgoResponse> response = ngoResource.addNgo(request);

		assertEquals(BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("location is missing", response.getBody().getResponseMessage());
	}

	@Test
	void testFetchAllNGOs_EmptyList() {
		when(ngoService.getByStatus("ACTIVE")).thenReturn(Collections.emptyList());

		ResponseEntity<NgoResponse> response = ngoResource.fetchAllNGOs();

		assertEquals(OK, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("No NGOs found", response.getBody().getResponseMessage());
	}

	@Test
	void testFetchNgoById_Found() {
		Ngo ngo = new Ngo();
		when(ngoService.getById(1)).thenReturn(ngo);

		ResponseEntity<NgoResponse> response = ngoResource.fetchNgoById(1);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getNgos().size());
	}

	@Test
	void testFetchNgoById_NotFound() {
		when(ngoService.getById(99)).thenReturn(null);

		ResponseEntity<NgoResponse> response = ngoResource.fetchNgoById(99);

		assertEquals(BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}

	@Test
	void testUpdateNGOStatus_Success() {
		Ngo ngo = new Ngo();
		when(ngoService.getById(1)).thenReturn(ngo);
		when(ngoService.addNgo(any(Ngo.class))).thenReturn(ngo);

		ResponseEntity<NgoResponse> response = ngoResource.updateNGOStatus(1, "APPROVED");

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
	}

	@Test
	void testDeleteNgoById_Success() {
		Ngo ngo = new Ngo();
		when(ngoService.getById(1)).thenReturn(ngo);
		when(ngoService.addNgo(any(Ngo.class))).thenReturn(ngo);

		ResponseEntity<NgoResponse> response = ngoResource.deleteNgoById(1);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("NGO deleted successful!!!", response.getBody().getResponseMessage());
	}

	@Test
	void testFetchNGOByStatus_Empty() {
		when(ngoService.getByStatus("PENDING")).thenReturn(Collections.emptyList());

		ResponseEntity<NgoResponse> response = ngoResource.fetchNGOByStatus("PENDING");

		assertEquals(OK, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("No NGOs found", response.getBody().getResponseMessage());
	}

	@Test
	void testFetchNGOByStatus_WithResults() {
		Ngo ngo = new Ngo();
		when(ngoService.getByStatus("ACTIVE")).thenReturn(List.of(ngo));

		ResponseEntity<NgoResponse> response = ngoResource.fetchNGOByStatus("ACTIVE");

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
	}
}
