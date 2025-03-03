package com.onlinefood.resource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.PayPalExecutePaymentRequest;
import com.onlinefood.dto.PayPalRedirecyResponse;
import com.onlinefood.dto.RegisterUserRequestDto;
import com.onlinefood.dto.UserDto;
import com.onlinefood.dto.UserLoginRequest;
import com.onlinefood.dto.UserLoginResponse;
import com.onlinefood.dto.UserResponseDto;
import com.onlinefood.dto.UserStatusUpdateRequestDto;
import com.onlinefood.entity.Address;
import com.onlinefood.entity.DeliveryAddress;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.PayPalWalletTransaction;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.exception.UserSaveFailedException;
import com.onlinefood.service.AddressService;
import com.onlinefood.service.DeliveryAddressService;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.PayPalWalletTransactionService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants.FoodStatus;
import com.onlinefood.utility.Constants.LocationStatus;
import com.onlinefood.utility.Constants.PayPalTransactionStatus;
import com.onlinefood.utility.Constants.PayPalTransactionType;
import com.onlinefood.utility.Constants.UserRole;
import com.onlinefood.utility.Constants.UserStatus;
import com.onlinefood.utility.JwtUtils;
import com.paypal.api.payments.Amount;
import com.paypal.api.payments.Details;
import com.paypal.api.payments.Item;
import com.paypal.api.payments.ItemList;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payer;
import com.paypal.api.payments.PayerInfo;
import com.paypal.api.payments.Payment;
import com.paypal.api.payments.PaymentExecution;
import com.paypal.api.payments.RedirectUrls;
import com.paypal.api.payments.Transaction;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;

import io.micrometer.common.util.StringUtils;
import jakarta.transaction.Transactional;

@Component
@Transactional
public class UserResource {

	private final Logger LOG = LoggerFactory.getLogger(UserResource.class);

	@Autowired
	private UserService userService;

	@Autowired
	private AddressService addressService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private FoodService foodService;

	@Autowired
	private JwtUtils jwtUtils;

	@Autowired
	private RestaurantService restaurantService;

	@Autowired
	private DeliveryAddressService deliveryAddressService;

	@Autowired
	private PayPalWalletTransactionService payPalWalletTransactionService;

	@Autowired
	private ObjectMapper objectMapper;

	private static final String CLIENT_ID = "AWCj50sD2RqtTEfzn4Fm0MFyKvjUE95bE8GqrHwFW2tCRc9kXfSbBNJJ1Wtw1Ip0HTegUsG7Cz4pMHpL"; // Enter
	// Id
	private static final String CLIENT_SECRET = "EPsKzTVq75ZYWBq4RZxVXOgzyWkxmWoGJm6Iyk5gcOPYXJjTHrVCtxoAk9i4iGusl5D7s5xKYSd0wHQp"; // Enter
	// Key
	private static final String MODE = "sandbox";

	public ResponseEntity<CommonApiResponse> registerAdmin(RegisterUserRequestDto registerRequest) {

		LOG.info("Request received for Register Admin");

		CommonApiResponse response = new CommonApiResponse();

		if (registerRequest == null) {
			response.setResponseMessage("user is null");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (registerRequest.getEmailId() == null || registerRequest.getPassword() == null) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User existingUser = this.userService.getUserByEmailAndStatus(registerRequest.getEmailId(),
				UserStatus.ACTIVE.value());

		if (existingUser != null) {
			response.setResponseMessage("User already register with this Email");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User user = RegisterUserRequestDto.toUserEntity(registerRequest);

		user.setRole(UserRole.ROLE_ADMIN.value());
		user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
		user.setStatus(UserStatus.ACTIVE.value());
		user.setWalletAmount(BigDecimal.ZERO);

		existingUser = this.userService.addUser(user);

		if (existingUser == null) {
			response.setResponseMessage("failed to register admin");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		response.setResponseMessage("Admin registered Successfully");
		response.setSuccess(true);

		LOG.info("Response Sent!!!");

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<CommonApiResponse> registerUser(RegisterUserRequestDto request) {

		LOG.info("Received request for register user");

		CommonApiResponse response = new CommonApiResponse();

		if (request == null) {
			response.setResponseMessage("user is null");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User existingUser = this.userService.getUserByEmailAndStatus(request.getEmailId(), UserStatus.ACTIVE.value());

		if (existingUser != null) {
			response.setResponseMessage("User with this Email Id already resgistered!!!");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (request.getRole() == null) {
			response.setResponseMessage("bad request ,Role is missing");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User user = RegisterUserRequestDto.toUserEntity(request);

		String encodedPassword = passwordEncoder.encode(user.getPassword());

		user.setStatus(UserStatus.ACTIVE.value());
		user.setPassword(encodedPassword);

		// delivery person is for seller, so we need to set Restaurant
		if (user.getRole().equals(UserRole.ROLE_DELIVERY.value())) {

			Restaurant restaurant = this.restaurantService.getById(request.getRestaurantId());

			if (restaurant == null) {
				response.setResponseMessage("Restaurant not found,");
				response.setSuccess(false);

				return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
			}

			user.setRestaurant(restaurant);

		}

		Address address = new Address();
		address.setCity(request.getCity());
		address.setPincode(request.getPincode());
		address.setStreet(request.getStreet());

		Address savedAddress = this.addressService.addAddress(address);

		if (savedAddress == null) {
			throw new UserSaveFailedException("Registration Failed because of Technical issue:(");
		}
		user.setWalletAmount(BigDecimal.ZERO);
		user.setAddress(savedAddress);
		existingUser = this.userService.addUser(user);

		if (existingUser == null) {
			throw new UserSaveFailedException("Registration Failed because of Technical issue:(");
		}

		response.setResponseMessage("User registered Successfully");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<UserLoginResponse> login(UserLoginRequest loginRequest) {

		LOG.info("Received request for User Login");

		UserLoginResponse response = new UserLoginResponse();

		if (loginRequest == null) {
			response.setResponseMessage("Missing Input");
			response.setSuccess(false);

			return new ResponseEntity<UserLoginResponse>(response, HttpStatus.BAD_REQUEST);
		}

		String jwtToken = null;
		User user = null;

		List<GrantedAuthority> authorities = Arrays.asList(new SimpleGrantedAuthority(loginRequest.getRole()));

		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmailId(),
					loginRequest.getPassword(), authorities));
		} catch (Exception ex) {
			response.setResponseMessage("Invalid email or password.");
			response.setSuccess(false);
			return new ResponseEntity<UserLoginResponse>(response, HttpStatus.BAD_REQUEST);
		}

		jwtToken = jwtUtils.generateToken(loginRequest.getEmailId());

		user = this.userService.getUserByEmailIdAndRoleAndStatus(loginRequest.getEmailId(), loginRequest.getRole(),
				UserStatus.ACTIVE.value());

		UserDto userDto = UserDto.toUserDtoEntity(user);

		// user is authenticated
		if (jwtToken != null) {
			response.setUser(userDto);
			response.setResponseMessage("Logged in sucessful");
			response.setSuccess(true);
			response.setJwtToken(jwtToken);
			return new ResponseEntity<UserLoginResponse>(response, HttpStatus.OK);
		}

		else {
			response.setResponseMessage("Failed to login");
			response.setSuccess(false);
			return new ResponseEntity<UserLoginResponse>(response, HttpStatus.BAD_REQUEST);
		}

	}

	public ResponseEntity<UserResponseDto> getUsersByRole(String role) {

		UserResponseDto response = new UserResponseDto();

		if (role == null) {
			response.setResponseMessage("missing role");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<User> users = new ArrayList<>();

		users = this.userService.getUserByRoleAndStatus(role, UserStatus.ACTIVE.value());

		if (users.isEmpty()) {
			response.setResponseMessage("No Users Found");
			response.setSuccess(false);
		}

		List<UserDto> userDtos = new ArrayList<>();

		for (User user : users) {

			if (role.equals(UserRole.ROLE_RESTAURANT.value())) {
				if (user.getRestaurant() != null
						&& !user.getRestaurant().getStatus().equals(LocationStatus.ACTIVE.value())) {
					user.setRestaurant(null);
				}
			}

			UserDto dto = UserDto.toUserDtoEntity(user);

			userDtos.add(dto);

		}

		response.setUsers(userDtos);
		response.setResponseMessage("User Fetched Successfully");
		response.setSuccess(true);

		return new ResponseEntity<UserResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<UserResponseDto> getUserById(int userId) {

		UserResponseDto response = new UserResponseDto();

		if (userId == 0) {
			response.setResponseMessage("missing user id");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User user = this.userService.getUserById(userId);

		if (user == null) {
			response.setResponseMessage("User not found");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		UserDto dto = UserDto.toUserDtoEntity(user);

		response.setUsers(Arrays.asList(dto));
		response.setResponseMessage("User Fetched Successfully");
		response.setSuccess(true);

		return new ResponseEntity<UserResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<CommonApiResponse> updateUserStatus(UserStatusUpdateRequestDto request) {

		LOG.info("Received request for updating the user status");

		CommonApiResponse response = new CommonApiResponse();

		if (request == null) {
			response.setResponseMessage("bad request, missing data");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (request.getUserId() == 0) {
			response.setResponseMessage("bad request, user id is missing");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User user = null;
		user = this.userService.getUserById(request.getUserId());

		user.setStatus(request.getStatus());

		User updatedUser = this.userService.updateUser(user);

		if (updatedUser == null) {
			throw new UserSaveFailedException("Failed to update the User status");
		}

		response.setResponseMessage("User " + request.getStatus() + " Successfully!!!");
		response.setSuccess(true);
		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<UserResponseDto> getDeliveryPersonsByRestaurant(int sellerId) {

		UserResponseDto response = new UserResponseDto();

		if (sellerId == 0) {
			response.setResponseMessage("missing seller id");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		Restaurant seller = this.restaurantService.getById(sellerId);

		if (seller == null) {
			response.setResponseMessage("Restaurant not found");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<User> users = new ArrayList<>();

		users = this.userService.getUserByRestaurantAndRoleAndStatusIn(seller, UserRole.ROLE_DELIVERY.value(),
				Arrays.asList(UserStatus.ACTIVE.value()));

		if (users.isEmpty()) {
			response.setResponseMessage("No Delivery Guys Found");
			response.setSuccess(false);
		}

		List<UserDto> userDtos = new ArrayList<>();

		for (User user : users) {

			UserDto dto = UserDto.toUserDtoEntity(user);
			userDtos.add(dto);

		}

		response.setUsers(userDtos);
		response.setResponseMessage("User Fetched Successfully");
		response.setSuccess(true);

		return new ResponseEntity<UserResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<CommonApiResponse> deleteRestaurant(int sellerId) {

		UserResponseDto response = new UserResponseDto();

		if (sellerId == 0) {
			response.setResponseMessage("missing seller id");
			response.setSuccess(false);
			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User seller = this.userService.getUserById(sellerId);

		if (seller == null) {
			response.setResponseMessage("Restaurant Manager not found");
			response.setSuccess(false);
			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		seller.setStatus(UserStatus.DEACTIVATED.value());
		this.userService.updateUser(seller);

		Restaurant restaurant = seller.getRestaurant();

		if (restaurant != null) {
			restaurant.setStatus(LocationStatus.DEACTIVATED.value());
			this.restaurantService.addRestaurant(restaurant);

			List<User> deliveryPersons = userService.getUserByRestaurantAndRoleAndStatusIn(restaurant,
					UserRole.ROLE_DELIVERY.value(), Arrays.asList(LocationStatus.ACTIVE.value()));

			if (!CollectionUtils.isEmpty(deliveryPersons)) {
				for (User deliveryPerson : deliveryPersons) {
					deliveryPerson.setStatus(UserStatus.DEACTIVATED.value());
				}

				userService.updateAllUser(deliveryPersons);
			}

			List<Food> foods = this.foodService.getAllFoodByRestaurantAndStatusIn(restaurant,
					Arrays.asList(FoodStatus.ACTIVE.value()));

			if (!CollectionUtils.isEmpty(foods)) {
				for (Food food : foods) {
					food.setStatus(FoodStatus.DEACTIVATED.value());
				}

				foodService.updateAllFood(foods);
			}

		}

		response.setResponseMessage("Restaurant Manager Deactivated Successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<CommonApiResponse> deleteDeliveryPerson(int deliveryId) {

		UserResponseDto response = new UserResponseDto();

		if (deliveryId == 0) {
			response.setResponseMessage("missing delivery person id");
			response.setSuccess(false);
			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User delivery = this.userService.getUserById(deliveryId);

		if (delivery == null) {
			response.setResponseMessage("Delivery Person not found");
			response.setSuccess(false);
			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		delivery.setStatus(UserStatus.DEACTIVATED.value());

		User deletedDelivery = this.userService.updateUser(delivery);

		// deactivating the seller
		if (deletedDelivery == null) {
			throw new UserSaveFailedException("Failed to deactivate the delivery person!!!");
		}

		response.setResponseMessage("Delivery Person Deactivated Successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<UserResponseDto> addCustomerDeliveryAddress(DeliveryAddress address) {

		UserResponseDto response = new UserResponseDto();

		if (address == null || address.getCustomerId() == 0) {
			response.setResponseMessage("missing input!!!");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User customer = this.userService.getUserById(address.getCustomerId());

		if (customer == null) {
			response.setResponseMessage("customer not found!!!");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		address.setUser(customer);
		address.setStatus(LocationStatus.ACTIVE.value());

		DeliveryAddress adddedAddress = this.deliveryAddressService.add(address);

		// deactivating the seller
		if (adddedAddress == null) {
			response.setResponseMessage("Failed to add the address");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User updatedCustomer = this.userService.getUserById(address.getCustomerId());

		response.setUsers(Arrays.asList(UserDto.toUserDtoEntity(updatedCustomer)));
		response.setResponseMessage("Delivery Address added successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<UserResponseDto>(response, HttpStatus.OK);

	}

	public ResponseEntity<UserResponseDto> getDeliveryAddress(int addressId) {

		UserResponseDto response = new UserResponseDto();

		if (addressId == 0) {
			response.setResponseMessage("missing input!!!");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		DeliveryAddress deliveryAddress = this.deliveryAddressService.getById(addressId);

		// deactivating the seller
		if (deliveryAddress == null) {
			response.setResponseMessage("Failed to delete the address");
			response.setSuccess(false);
			return new ResponseEntity<UserResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		deliveryAddress.setStatus(LocationStatus.DEACTIVATED.value());

		this.deliveryAddressService.add(deliveryAddress);

		User updatedCustomer = this.userService.getUserById(deliveryAddress.getUser().getId());

		response.setUsers(Arrays.asList(UserDto.toUserDtoEntity(updatedCustomer)));
		response.setResponseMessage("Delivery Address added successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<UserResponseDto>(response, HttpStatus.OK);

	}

	public ResponseEntity<PayPalRedirecyResponse> authorizePayment(User request) throws PayPalRESTException {

		PayPalRedirecyResponse response = new PayPalRedirecyResponse();

		if (request == null) {
			response.setResponseMessage("Invalid Input");
			response.setSuccess(false);
			return new ResponseEntity<PayPalRedirecyResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (request.getId() == 0 || request.getWalletAmount() == null
				|| request.getWalletAmount().compareTo(BigDecimal.ZERO) <= 0) {
			response.setResponseMessage("No Users Found");
			response.setSuccess(false);
			return new ResponseEntity<PayPalRedirecyResponse>(response, HttpStatus.BAD_REQUEST);
		}

		User customer = this.userService.getUserById(request.getId());

		if (customer == null || !customer.getRole().equals(UserRole.ROLE_CUSTOMER.value())) {
			response.setResponseMessage("Customer Not Found");
			response.setSuccess(false);
			return new ResponseEntity<PayPalRedirecyResponse>(response, HttpStatus.BAD_REQUEST);
		}

		// start authorize code

		String approvalLink = getPayPalAuthorizeLink(customer, request.getWalletAmount());
		// redirect to paypal page now

		if (StringUtils.isEmpty(approvalLink)) {
			response.setResponseMessage("Internal Error!!!");
			response.setSuccess(false);
			return new ResponseEntity<PayPalRedirecyResponse>(response, HttpStatus.BAD_REQUEST);
		}

		System.out.println(approvalLink);

		response.setRedirectTo(approvalLink);
		response.setResponseMessage("Redirect Link formed!!!");
		response.setSuccess(true);
		return new ResponseEntity<PayPalRedirecyResponse>(response, HttpStatus.OK);

	}

	private String getPayPalAuthorizeLink(User customer, BigDecimal walletAmout) throws PayPalRESTException {

		Payer payer = new Payer();
		payer.setPaymentMethod("paypal");

		PayerInfo payerInfo = new PayerInfo();
		payerInfo.setFirstName(customer.getFirstName()).setEmail(customer.getEmailId())
				.setLastName(customer.getLastName());

		payer.setPayerInfo(payerInfo);

		RedirectUrls redirectUrls = getRedirectURLs();

		List<Transaction> transactions = new ArrayList<>();

		Details details = new Details();
		// details.setShipping("0.0");
		details.setSubtotal(String.valueOf(walletAmout));
		// details.setTax("0.0");
		// System.out.println("total from cart :"+String.valueOf(new
		// CartDaoImp().totalPriceFromCart(cartDetail.get(0).getUserId())));

		Amount amount = new Amount();
		amount.setCurrency("USD");
		amount.setTotal(String.valueOf(walletAmout));
		amount.setDetails(details);

		Transaction transaction = new Transaction();
		transaction.setAmount(amount);
		transaction.setDescription("Online Bidding System - Wallet Update");

		ItemList itemList = new ItemList();
		List<Item> items = new ArrayList<>();

		Item item = new Item();
		item.setCurrency("USD");
		item.setName("Wallet Update - Online Bidding System");
		item.setQuantity(String.valueOf(1));
		item.setPrice(String.valueOf(walletAmout));

		items.add(item);

		itemList.setItems(items);
		transaction.setItemList(itemList);

		transactions.add(transaction);

		Payment requestPayment = new Payment();
		requestPayment.setTransactions(transactions);
		requestPayment.setRedirectUrls(redirectUrls);
		requestPayment.setPayer(payer);
		requestPayment.setIntent("authorize");

		try {
			System.out.println(objectMapper.writeValueAsString(requestPayment));
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		APIContext apiContext = new APIContext(CLIENT_ID, CLIENT_SECRET, MODE);
		Payment approvedPayment = requestPayment.create(apiContext);

		String approvalLink = getApprovalLink(approvedPayment);

		System.out.println(approvalLink);

		PayPalWalletTransaction authorizeTransaction = new PayPalWalletTransaction();
		authorizeTransaction.setAmount(walletAmout);
		authorizeTransaction.setCustomer(customer);
		authorizeTransaction.setDateTime(
				String.valueOf(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()));
		authorizeTransaction.setType(PayPalTransactionType.AUTHORIZE.value());

		if (approvalLink == null) {
			authorizeTransaction.setStatus(PayPalTransactionStatus.FAILED.value());
		} else {

			String token = getTokenFromApprovalURL(approvalLink);

			authorizeTransaction.setReturnURL(approvalLink);
			authorizeTransaction.setStatus(PayPalTransactionStatus.SUCCESS.value());
			authorizeTransaction.setToken(token);
		}

		this.payPalWalletTransactionService.addTransaction(authorizeTransaction);

		return approvalLink;
	}

	private RedirectUrls getRedirectURLs() {
		RedirectUrls redirectUrls = new RedirectUrls();
		redirectUrls.setCancelUrl("http://localhost:3000/customer/wallet/update/cancel");
		redirectUrls.setReturnUrl("http://localhost:3000/customer/wallet/update/response");

		return redirectUrls;
	}

	private String getApprovalLink(Payment approvedPayment) {
		List<Links> links = approvedPayment.getLinks();
		String approvalLink = null;

		for (Links link : links) {
			if (link.getRel().equalsIgnoreCase("approval_url")) {
				approvalLink = link.getHref();
				break;
			}
		}
		System.out.println(approvalLink);
		return approvalLink;
	}

	public ResponseEntity<CommonApiResponse> executePayment(PayPalExecutePaymentRequest request) {

		LOG.info("Request received for executing the payment request");

		CommonApiResponse response = new CommonApiResponse();

		System.out.println(request);

		if (request == null) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (request.getPayerId() == null || request.getPaymentId() == null || request.getToken() == null) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		PayPalWalletTransaction authTxn = this.payPalWalletTransactionService.getByTokenAndType(request.getToken(),
				PayPalTransactionType.AUTHORIZE.value());

		User customer = authTxn.getCustomer();

		try {

			PaymentExecution paymentExecution = new PaymentExecution();
			paymentExecution.setPayerId(request.getPayerId());

			Payment payment = new Payment().setId(request.getPaymentId());

			APIContext apiContext = new APIContext(CLIENT_ID, CLIENT_SECRET, MODE);

			Payment responsePayment = payment.execute(apiContext, paymentExecution);

			PayPalWalletTransaction paymentTransaction = new PayPalWalletTransaction();
			paymentTransaction.setAmount(authTxn.getAmount());
			paymentTransaction.setCustomer(authTxn.getCustomer());
			paymentTransaction.setDateTime(
					String.valueOf(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()));
			paymentTransaction.setType(PayPalTransactionType.PAYMENT.value());

			if (responsePayment == null) {
				paymentTransaction.setStatus(PayPalTransactionStatus.FAILED.value());
			} else {

				paymentTransaction.setStatus(PayPalTransactionStatus.SUCCESS.value());
				paymentTransaction.setToken(request.getToken());
			}

			this.payPalWalletTransactionService.addTransaction(paymentTransaction);

			customer.setWalletAmount(authTxn.getAmount().add(customer.getWalletAmount()));

			this.userService.addUser(customer);

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}

		response.setResponseMessage("Wallet Updated Successful!!");
		response.setSuccess(true);

		LOG.info("Response Sent!!!");

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);
	}

	private String getTokenFromApprovalURL(String approvalLink) {
		// Regular expression pattern to match the token
		Pattern pattern = Pattern.compile("token=([a-zA-Z0-9\\-]+)");
		Matcher matcher = pattern.matcher(approvalLink);

		// Find the token if it exists
		if (matcher.find()) {
			String token = matcher.group(1);
			System.out.println("Token: " + token);
			return token;
		} else {
			System.out.println("Token not found.");
			return null;
		}
	}

}
