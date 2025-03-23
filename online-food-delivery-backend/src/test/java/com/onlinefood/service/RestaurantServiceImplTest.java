package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import com.onlinefood.dao.RestaurantDao;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.utility.Constants.LocationStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class RestaurantServiceImplTest {

    @Mock
    private RestaurantDao restaurantDao;

    @InjectMocks
    private RestaurantServiceImpl restaurantService;

    private Restaurant restaurant;
    private Location location;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        location = new Location();
        location.setId(1);
        location.setCity("Mumbai");

        restaurant = new Restaurant();
        restaurant.setId(1);
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Main St");
        restaurant.setLocation(location);
        restaurant.setStatus(LocationStatus.ACTIVE.value());
        restaurant.setEmailId("test@resto.com");
        restaurant.setManagerContact("9876543210");
        restaurant.setLatitude(19.0760);
        restaurant.setLongitude(72.8777);
        restaurant.setDescription("Delicious food");
    }

    @Test
    void testAddRestaurant() {
        when(restaurantDao.save(restaurant)).thenReturn(restaurant);

        Restaurant saved = restaurantService.addRestaurant(restaurant);

        assertNotNull(saved);
        assertEquals("Test Restaurant", saved.getName());
        verify(restaurantDao, times(1)).save(restaurant);
    }

    @Test
    void testGetByLocationAndStatus() {
        List<Restaurant> mockList = Arrays.asList(restaurant);
        when(restaurantDao.findByLocationAndStatus(location, LocationStatus.ACTIVE.value())).thenReturn(mockList);

        List<Restaurant> result = restaurantService.getByLocation(location, LocationStatus.ACTIVE.value());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Restaurant", result.get(0).getName());
        verify(restaurantDao, times(1)).findByLocationAndStatus(location, LocationStatus.ACTIVE.value());
    }

    @Test
    void testGetById_Found() {
        when(restaurantDao.findById(1)).thenReturn(Optional.of(restaurant));

        Restaurant found = restaurantService.getById(1);

        assertNotNull(found);
        assertEquals(1, found.getId());
        verify(restaurantDao, times(1)).findById(1);
    }

    @Test
    void testGetById_NotFound() {
        when(restaurantDao.findById(999)).thenReturn(Optional.empty());

        Restaurant found = restaurantService.getById(999);

        assertNull(found);
        verify(restaurantDao, times(1)).findById(999);
    }

    @Test
    void testUpdateAll() {
        List<Restaurant> restaurants = Arrays.asList(restaurant);
        when(restaurantDao.saveAll(restaurants)).thenReturn(restaurants);

        List<Restaurant> updated = restaurantService.updateAll(restaurants);

        assertNotNull(updated);
        assertEquals(1, updated.size());
        verify(restaurantDao, times(1)).saveAll(restaurants);
    }

    @Test
    void testGetByStatus() {
        List<Restaurant> activeRestaurants = Arrays.asList(restaurant);
        when(restaurantDao.findByStatus(LocationStatus.ACTIVE.value())).thenReturn(activeRestaurants);

        List<Restaurant> result = restaurantService.getByStatus(LocationStatus.ACTIVE.value());

        assertNotNull(result);
        assertEquals("Test Restaurant", result.get(0).getName());
        verify(restaurantDao, times(1)).findByStatus(LocationStatus.ACTIVE.value());
    }
}
