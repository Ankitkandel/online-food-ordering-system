package com.onlinefood.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.LocationResponse;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.exception.LocationSaveFailedException;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.LocationService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class LocationResourseTest {

	@InjectMocks
	private LocationResourse locationResourse;

	@Mock
	private LocationService locationService;

	@Mock
	private FoodService foodService;

	@Mock
	private RestaurantService restaurantService;

	@Mock
	private UserService userService;

	@BeforeEach
	void setup() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testAddLocationSuccess() {
		Location location = new Location();
		location.setCity("City");
		location.setDowntown("Downtown");

		when(locationService.addLocation(any(Location.class))).thenReturn(location);

		ResponseEntity<CommonApiResponse> response = locationResourse.addLocation(location);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Location Added Successful", response.getBody().getResponseMessage());
	}

	@Test
	void testAddLocationFailure_NullLocation() {
		ResponseEntity<CommonApiResponse> response = locationResourse.addLocation(null);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}

	@Test
	void testAddLocationFailure_SaveFailed() {
		Location location = new Location();

		when(locationService.addLocation(any())).thenReturn(null);

		assertThrows(LocationSaveFailedException.class, () -> locationResourse.addLocation(location));
	}

	@Test
	void testFetchAllLocationSuccess() {
		Location loc1 = new Location();
		loc1.setCity("City1");
		List<Location> locations = Arrays.asList(loc1);

		when(locationService.getAllLocationsByStatus(Constants.LocationStatus.ACTIVE.value())).thenReturn(locations);

		ResponseEntity<LocationResponse> response = locationResourse.fetchAllLocation();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getLocations().size());
	}

	@Test
	void testFetchAllLocationEmpty() {
		when(locationService.getAllLocationsByStatus(Constants.LocationStatus.ACTIVE.value()))
				.thenReturn(Collections.emptyList());

		ResponseEntity<LocationResponse> response = locationResourse.fetchAllLocation();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("No Locations found", response.getBody().getResponseMessage());
	}

	@Test
	void testDeleteLocationSuccess() {
		Location location = new Location();
		location.setId(1);

		Restaurant restaurant = new Restaurant();
		restaurant.setId(1);

		User user = new User();
		user.setId(1);

		Food food = new Food();
		food.setId(1);

		when(locationService.getById(1)).thenReturn(location);
		when(restaurantService.getByLocation(any(), anyString())).thenReturn(Arrays.asList(restaurant));
		when(userService.getUserByRestaurantAndRoleAndStatusIn(any(), anyString(), anyList()))
				.thenReturn(Arrays.asList(user));
		when(foodService.getAllFoodByRestaurantAndStatusIn(any(), anyList())).thenReturn(Arrays.asList(food));
		when(locationService.addLocation(any())).thenReturn(location);
		when(restaurantService.updateAll(anyList())).thenReturn(Arrays.asList(restaurant));

		ResponseEntity<CommonApiResponse> response = locationResourse.deleteLocation(1);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
	}

	@Test
	void testDeleteLocationWithInvalidId() {
		ResponseEntity<CommonApiResponse> response = locationResourse.deleteLocation(0);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("missing location Id", response.getBody().getResponseMessage());
	}

	@Test
	void testDeleteLocationNotFound() {
		when(locationService.getById(99)).thenReturn(null);

		ResponseEntity<CommonApiResponse> response = locationResourse.deleteLocation(99);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("location not found", response.getBody().getResponseMessage());
	}

	@Test
	void testDeleteLocationSaveFails() {
		Location location = new Location();
		when(locationService.getById(5)).thenReturn(location);
		when(restaurantService.getByLocation(any(), anyString())).thenReturn(Collections.emptyList());
		when(locationService.addLocation(any())).thenReturn(null); // Simulate failure

		assertThrows(LocationSaveFailedException.class, () -> locationResourse.deleteLocation(5));
	}
}
