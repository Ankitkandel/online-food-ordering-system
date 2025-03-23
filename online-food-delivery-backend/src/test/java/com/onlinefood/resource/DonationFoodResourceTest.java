package com.onlinefood.resource;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.onlinefood.dto.AddDonationFoodRequest;
import com.onlinefood.dto.DonationFoodResponse;
import com.onlinefood.entity.*;
import com.onlinefood.service.*;

import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.utility.Constants.DonatedFoodStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class DonationFoodResourceTest {

	@InjectMocks
	private DonationFoodResource resource;

	@Mock
	private DonationFoodService donationFoodService;

	@Mock
	private NgoService ngoService;

	@Mock
	private RestaurantService restaurantService;

	@Mock
	private LocationService locationService;

	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	public void testAddFood_Success() {
		AddDonationFoodRequest request = new AddDonationFoodRequest();
		request.setRestaurantId(1);
		request.setName("Rice");
		request.setCategory("Grain");
		request.setDescription("Cooked rice");
		request.setQuantity(10);

		Restaurant restaurant = new Restaurant();
		restaurant.setId(1);

		DonationFood food = new DonationFood();
		food.setId(1);

		when(restaurantService.getById(1)).thenReturn(restaurant);
		when(donationFoodService.addDonation(any(DonationFood.class))).thenReturn(food);

		ResponseEntity<CommonApiResponse> response = resource.addFood(request);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Donation Food added successful", response.getBody().getResponseMessage());
	}

	@Test
	public void testGetFoodsByRestaurant_Success() {
		Restaurant restaurant = new Restaurant();
		restaurant.setId(1);

		DonationFood food = new DonationFood();
		food.setId(1);

		when(restaurantService.getById(1)).thenReturn(restaurant);
		when(donationFoodService.getByRestaurantsAndStatus(restaurant, "AVAILABLE")).thenReturn(Arrays.asList(food));

		ResponseEntity<DonationFoodResponse> response = resource.getFoodsByRestaurant(1, "AVAILABLE");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getDonationFoods().size());
	}

	@Test
	public void testGetAllRestaurantDonationFoods_Empty() {
		when(donationFoodService.getAll()).thenReturn(Collections.emptyList());

		ResponseEntity<DonationFoodResponse> response = resource.getAllRestaurantDonationFoods();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("No foods found", response.getBody().getResponseMessage());
	}

	@Test
	public void testGetAllDonationFoodByLocation_Success() {
		Location location = new Location();
		location.setId(1);

		DonationFood food = new DonationFood();
		food.setId(1);

		when(locationService.getById(1)).thenReturn(location);
		when(donationFoodService.getByLocationAndStatus(location, DonatedFoodStatus.AVAILABLE.value()))
				.thenReturn(List.of(food));

		ResponseEntity<DonationFoodResponse> response = resource.getAllDonationFoodByLocation(1);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getDonationFoods().size());
	}

	@Test
	public void testGetDonationFoodsByNGO_Success() {
		Ngo ngo = new Ngo();
		ngo.setId(1);

		DonationFood food = new DonationFood();
		food.setId(1);

		when(ngoService.getById(1)).thenReturn(ngo);
		when(donationFoodService.getByngo(ngo)).thenReturn(List.of(food));

		ResponseEntity<DonationFoodResponse> response = resource.getDonationFoodsByNGO(1);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getDonationFoods().size());
	}

	@Test
	public void testUpdateDonation_Success() {
		DonationFood food = new DonationFood();
		food.setId(1);
		food.setStatus(DonatedFoodStatus.AVAILABLE.value());

		Ngo ngo = new Ngo();
		ngo.setId(1);

		when(donationFoodService.getById(1)).thenReturn(food);
		when(ngoService.getById(1)).thenReturn(ngo);
		when(donationFoodService.addDonation(any(DonationFood.class))).thenReturn(food);

		ResponseEntity<DonationFoodResponse> response = resource.updateDonation(1, 1);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Donation Food Status updated successful!!!", response.getBody().getResponseMessage());
	}

	@Test
	public void testUpdateDonation_AlreadyCollected() {
		DonationFood food = new DonationFood();
		food.setId(1);
		food.setStatus(DonatedFoodStatus.COLLECTED.value());

		when(donationFoodService.getById(1)).thenReturn(food);

		ResponseEntity<DonationFoodResponse> response = resource.updateDonation(1, 1);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("Donated Food already collected by other NGO", response.getBody().getResponseMessage());
	}

	@Test
	public void testAddFood_MissingRestaurantId() {
		AddDonationFoodRequest request = new AddDonationFoodRequest();
		request.setRestaurantId(0); // invalid input

		ResponseEntity<CommonApiResponse> response = resource.addFood(request);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("missing input", response.getBody().getResponseMessage());
	}

	@Test
	public void testGetFoodsByRestaurant_InvalidId() {
		when(restaurantService.getById(0)).thenReturn(null);

		ResponseEntity<DonationFoodResponse> response = resource.getFoodsByRestaurant(0, "AVAILABLE");

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("Restaurant not found", response.getBody().getResponseMessage());
	}
}
