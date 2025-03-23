package com.onlinefood.service;

import com.onlinefood.dao.DonationFoodDao;
import com.onlinefood.entity.*;
import com.onlinefood.utility.Constants.LocationStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DonationFoodServiceImplTest {

	@Mock
	private DonationFoodDao donationFoodDao;

	@InjectMocks
	private DonationFoodServiceImpl donationFoodService;

	private DonationFood donationFood;
	private Restaurant restaurant;
	private Ngo ngo;
	private Location location;

	@BeforeEach
	void setUp() {
	    MockitoAnnotations.openMocks(this);

	    User restaurantManager = new User();
	    restaurantManager.setId(101);
	    restaurantManager.setFirstName("Oliver");
	    restaurantManager.setLastName("Smith");
	    restaurantManager.setEmailId("oliver.smith@restaurantuk.com");
	    restaurantManager.setPassword("restoPass123");

	    User ngoManager = new User();
	    ngoManager.setId(102);
	    ngoManager.setFirstName("Emily");
	    ngoManager.setLastName("Clark");
	    ngoManager.setEmailId("emily.clark@ngouk.org");
	    ngoManager.setPassword("ngoPass456");

	    restaurant = new Restaurant();
	    restaurant.setId(1);
	    restaurant.setName("The Green Fork");
	    restaurant.setAddress("221B Baker Street, London");
	    restaurant.setManager(restaurantManager);

	    ngo = new Ngo();
	    ngo.setId(1);
	    ngo.setName("FoodAid UK");
	    ngo.setAddress("14 Charity Lane, Manchester");
	    ngo.setNgo_manager(ngoManager);

	    location = new Location();
	    location.setId(1);
	    location.setCity("Manchester");
	    location.setDowntown("Greater Manchester");
	    location.setLatitude(53.4808);
	    location.setLongitude(-2.2426);
	    location.setStatus(LocationStatus.ACTIVE.value());

	    donationFood = new DonationFood();
	    donationFood.setId(1);
	    donationFood.setName("Shepherd's Pie");
	    donationFood.setDescription("Traditional British meat pie");
	    donationFood.setCategory("Hot Meal");
	    donationFood.setQuantity(15);
	    donationFood.setStatus(LocationStatus.ACTIVE.value());
	    donationFood.setRestaurant(restaurant);
	    donationFood.setNgo(ngo);
	}


	@Test
	void testAddDonation() {
		when(donationFoodDao.save(donationFood)).thenReturn(donationFood);

		DonationFood result = donationFoodService.addDonation(donationFood);

		assertNotNull(result);
		assertEquals(donationFood.getName(), result.getName());
		verify(donationFoodDao, times(1)).save(donationFood);
	}

	@Test
	void testGetById() {
		when(donationFoodDao.findById(1)).thenReturn(Optional.of(donationFood));

		DonationFood result = donationFoodService.getById(1);

		assertNotNull(result);
		assertEquals(1, result.getId());
		verify(donationFoodDao, times(1)).findById(1);
	}

	@Test
	void testGetByRestaurants() {
		List<DonationFood> mockList = List.of(donationFood);
		when(donationFoodDao.findByRestaurant(restaurant)).thenReturn(mockList);

		List<DonationFood> result = donationFoodService.getByRestaurants(restaurant);

		assertEquals(1, result.size());
		verify(donationFoodDao, times(1)).findByRestaurant(restaurant);
	}

	@Test
	void testGetByRestaurantsAndStatus() {
		List<DonationFood> mockList = List.of(donationFood);
		when(donationFoodDao.findByRestaurantAndStatus(restaurant, LocationStatus.ACTIVE.value())).thenReturn(mockList);

		List<DonationFood> result = donationFoodService.getByRestaurantsAndStatus(restaurant, LocationStatus.ACTIVE.value());

		assertEquals(1, result.size());
		assertEquals(LocationStatus.ACTIVE.value(), result.get(0).getStatus());
		verify(donationFoodDao, times(1)).findByRestaurantAndStatus(restaurant, LocationStatus.ACTIVE.value());
	}

	@Test
	void testGetAll() {
		when(donationFoodDao.findAll()).thenReturn(List.of(donationFood));

		List<DonationFood> result = donationFoodService.getAll();

		assertFalse(result.isEmpty());
		verify(donationFoodDao, times(1)).findAll();
	}

	@Test
	void testGetByLocationAndStatus() {
		List<DonationFood> mockList = List.of(donationFood);
		when(donationFoodDao.findByLocationAndStatus(location, LocationStatus.ACTIVE.value())).thenReturn(mockList);

		List<DonationFood> result = donationFoodService.getByLocationAndStatus(location, LocationStatus.ACTIVE.value());

		assertEquals(1, result.size());
		assertEquals(LocationStatus.ACTIVE.value(), result.get(0).getStatus());
		verify(donationFoodDao, times(1)).findByLocationAndStatus(location, LocationStatus.ACTIVE.value());
	}

	@Test
	void testGetByNgo() {
		List<DonationFood> mockList = List.of(donationFood);
		when(donationFoodDao.findByNgo(ngo)).thenReturn(mockList);

		List<DonationFood> result = donationFoodService.getByngo(ngo);

		assertEquals(1, result.size());
		assertEquals(ngo.getId(), result.get(0).getNgo().getId());
		verify(donationFoodDao, times(1)).findByNgo(ngo);
	}
}
