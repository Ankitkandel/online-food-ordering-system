package com.onlinefood.service;

import com.onlinefood.dao.DeliveryAddressDao;
import com.onlinefood.entity.*;
import com.onlinefood.utility.Constants.LocationStatus;
import com.onlinefood.utility.Constants.UserStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeliveryAddressServiceImplTest {

	@Mock
	private DeliveryAddressDao deliveryAddressDao;

	@InjectMocks
	private DeliveryAddressServiceImpl deliveryAddressService;

	private User user;
	private DeliveryAddress address;

	@BeforeEach
	void setUp() {
		// Address for main user
		Address userAddress = new Address();
		userAddress.setId(1);
		userAddress.setStreet("Sunset Blvd");
		userAddress.setCity("Snack City");
		userAddress.setPincode(123456);

		// Location
		Location location = new Location();
		location.setId(1);
		location.setCity("Snack City");
		location.setDowntown("Downtown");
		location.setLatitude(12.34);
		location.setLongitude(56.78);
		location.setStatus(LocationStatus.ACTIVE.value());

		// Manager for Restaurant
		User restaurantManager = new User();
		restaurantManager.setId(2);
		restaurantManager.setFirstName("Bob");
		restaurantManager.setLastName("Chef");
		restaurantManager.setEmailId("bob@restaurant.com");
		restaurantManager.setPassword("bobpass");
		restaurantManager.setPhoneNo("8888888888");
		restaurantManager.setRole("RESTAURANT_MANAGER");
		restaurantManager.setStatus(UserStatus.ACTIVE.value());
		restaurantManager.setWalletAmount(BigDecimal.valueOf(500.00));

		// Restaurant
		Restaurant restaurant = new Restaurant();
		restaurant.setId(1);
		restaurant.setName("Tasty Bites");
		restaurant.setAddress("123 Main St");
		restaurant.setLocation(location);
		restaurant.setEmailId("tasty@bites.com");
		restaurant.setLatitude(11.11);
		restaurant.setLongitude(22.22);
		restaurant.setStatus(LocationStatus.ACTIVE.value());
		restaurant.setDescription("Great food");
		restaurant.setManager(restaurantManager);

		// Manager for NGO
		User ngoManager = new User();
		ngoManager.setId(3);
		ngoManager.setFirstName("Carol");
		ngoManager.setLastName("Giver");
		ngoManager.setEmailId("carol@ngo.com");
		ngoManager.setPassword("carolpass");
		ngoManager.setPhoneNo("7777777777");
		ngoManager.setRole("NGO_MANAGER");
		ngoManager.setStatus(UserStatus.ACTIVE.value());
		ngoManager.setWalletAmount(BigDecimal.valueOf(300.00));

		// NGO
		Ngo ngo = new Ngo();
		ngo.setId(1);
		ngo.setName("Food4All");
		ngo.setAddress("NGO Street");
		ngo.setLocation(location);
		ngo.setEmailId("help@ngo.com");
		ngo.setLatitude(33.33);
		ngo.setLongitude(44.44);
		ngo.setStatus(LocationStatus.ACTIVE.value());
		ngo.setDescription("Helping the needy");
		ngo.setNgo_manager(ngoManager);

		// Main user who adds delivery address
		user = new User();
		user.setId(1);
		user.setFirstName("Alice");
		user.setLastName("Wonder");
		user.setEmailId("alice@example.com");
		user.setPassword("secret");
		user.setPhoneNo("9999999999");
		user.setRole("CUSTOMER");
		user.setAddress(userAddress);
		user.setRestaurant(restaurant);
		user.setNgo(ngo);
		user.setStatus(UserStatus.ACTIVE.value());
		user.setWalletAmount(BigDecimal.valueOf(100.00));

		// Delivery Address
		address = new DeliveryAddress();
		address.setId(1);
		address.setAddressLine("Flat 101, Sunrise Apartments");
		address.setCity("Snack City");
		address.setDowntown("Downtown");
		address.setLatitude(12.345);
		address.setLongitude(67.890);
		address.setStatus(LocationStatus.ACTIVE.value());
		address.setUser(user);

		user.setDeliveryAddresses(List.of(address));
	}

	@Test
	void testAddAddress() {
		when(deliveryAddressDao.save(address)).thenReturn(address);

		DeliveryAddress result = deliveryAddressService.add(address);

		assertNotNull(result);
		assertEquals("Snack City", result.getCity());
		assertEquals("Alice", result.getUser().getFirstName());
		assertEquals("Tasty Bites", result.getUser().getRestaurant().getName());
		assertEquals("Food4All", result.getUser().getNgo().getName());
		verify(deliveryAddressDao, times(1)).save(address);
	}

	@Test
	void testGetById_Found() {
		when(deliveryAddressDao.findById(1)).thenReturn(Optional.of(address));

		DeliveryAddress result = deliveryAddressService.getById(1);

		assertNotNull(result);
		assertEquals("Flat 101, Sunrise Apartments", result.getAddressLine());
		assertEquals("9999999999", result.getUser().getPhoneNo());
		verify(deliveryAddressDao, times(1)).findById(1);
	}

	@Test
	void testGetById_NotFound() {
		when(deliveryAddressDao.findById(99)).thenReturn(Optional.empty());

		DeliveryAddress result = deliveryAddressService.getById(99);

		assertNull(result);
		verify(deliveryAddressDao, times(1)).findById(99);
	}
}
