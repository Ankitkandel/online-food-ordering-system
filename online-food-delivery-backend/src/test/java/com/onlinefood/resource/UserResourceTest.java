package com.onlinefood.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.RegisterUserRequestDto;
import com.onlinefood.dto.UserLoginRequest;
import com.onlinefood.dto.UserLoginResponse;
import com.onlinefood.entity.Address;
import com.onlinefood.entity.User;
import com.onlinefood.service.AddressService;
import com.onlinefood.service.DeliveryAddressService;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.PayPalWalletTransactionService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants.UserRole;
import com.onlinefood.utility.Constants.UserStatus;
import com.onlinefood.utility.JwtUtils;

@ExtendWith(MockitoExtension.class)
class UserResourceTest {

	@InjectMocks
	private UserResource userResource;

	@Mock
	private UserService userService;

	@Mock
	private AddressService addressService;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private AuthenticationManager authenticationManager;

	@Mock
	private FoodService foodService;

	@Mock
	private JwtUtils jwtUtils;

	@Mock
	private RestaurantService restaurantService;

	@Mock
	private DeliveryAddressService deliveryAddressService;

	@Mock
	private PayPalWalletTransactionService payPalWalletTransactionService;

	@Mock
	private ObjectMapper objectMapper;
	
	private User sampleUser;
	
	@BeforeEach
    void setup() {
        sampleUser = new User();
        sampleUser.setId(1);
        sampleUser.setFirstName("John");
        sampleUser.setEmailId("john@example.com");
        sampleUser.setRole("CUSTOMER");
        sampleUser.setStatus("ACTIVE");
    }

	@Test
	void testRegisterAdmin_Success() {
		RegisterUserRequestDto dto = new RegisterUserRequestDto();
		dto.setEmailId("admin@example.com");
		dto.setPassword("admin123");

		when(userService.getUserByEmailAndStatus(dto.getEmailId(), UserStatus.ACTIVE.value())).thenReturn(null);
		when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPass");

		User mockUser = new User();
		mockUser.setId(1);
		when(userService.addUser(any(User.class))).thenReturn(mockUser);

		ResponseEntity<CommonApiResponse> response = userResource.registerAdmin(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Admin registered Successfully", response.getBody().getResponseMessage());
	}

	@Test
	void testRegisterAdmin_EmailAlreadyExists() {
		RegisterUserRequestDto dto = new RegisterUserRequestDto();
		dto.setEmailId("admin@example.com");
		dto.setPassword("admin123");

		when(userService.getUserByEmailAndStatus(dto.getEmailId(), UserStatus.ACTIVE.value())).thenReturn(new User());

		ResponseEntity<CommonApiResponse> response = userResource.registerAdmin(dto);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("User already register with this Email", response.getBody().getResponseMessage());
	}

	@Test
	void testRegisterUser_Success() {
		RegisterUserRequestDto dto = new RegisterUserRequestDto();
		dto.setEmailId("user@example.com");
		dto.setPassword("user123");
		dto.setRole(UserRole.ROLE_CUSTOMER.value());
		dto.setCity("City");
		dto.setStreet("Street");

		when(userService.getUserByEmailAndStatus(dto.getEmailId(), UserStatus.ACTIVE.value())).thenReturn(null);

		when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPass");

		Address savedAddress = new Address();
		savedAddress.setId(1);
		when(addressService.addAddress(any(Address.class))).thenReturn(savedAddress);

		User savedUser = new User();
		savedUser.setId(2);
		when(userService.addUser(any(User.class))).thenReturn(savedUser);

		ResponseEntity<CommonApiResponse> response = userResource.registerUser(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("User registered Successfully", response.getBody().getResponseMessage());
	}

	@Test
	void testRegisterUser_MissingRole() {
		RegisterUserRequestDto dto = new RegisterUserRequestDto();
		dto.setEmailId("user@example.com");
		dto.setPassword("user123");

		when(userService.getUserByEmailAndStatus(dto.getEmailId(), UserStatus.ACTIVE.value())).thenReturn(null);

		ResponseEntity<CommonApiResponse> response = userResource.registerUser(dto);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("bad request ,Role is missing", response.getBody().getResponseMessage());
	}

	@Test
	void testRegisterUser_DeliveryPersonWithInvalidRestaurant() {
		RegisterUserRequestDto dto = new RegisterUserRequestDto();
		dto.setEmailId("delivery@example.com");
		dto.setPassword("pass");
		dto.setRole(UserRole.ROLE_DELIVERY.value());
		dto.setRestaurantId(99);

		when(userService.getUserByEmailAndStatus(dto.getEmailId(), UserStatus.ACTIVE.value())).thenReturn(null);

		when(restaurantService.getById(dto.getRestaurantId())).thenReturn(null);

		ResponseEntity<CommonApiResponse> response = userResource.registerUser(dto);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("Restaurant not found,", response.getBody().getResponseMessage());
	}

	@Test
	void testRegisterAdmin_NullRequest() {
		ResponseEntity<CommonApiResponse> response = userResource.registerAdmin(null);
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
	}


	
	
	
}
