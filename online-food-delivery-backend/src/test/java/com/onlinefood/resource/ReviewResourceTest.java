package com.onlinefood.resource;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.onlinefood.dto.AddReviewRequest;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.dto.FoodReviewResponseDto;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Review;
import com.onlinefood.entity.User;
import com.onlinefood.exception.ReviewSaveFailedException;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.ReviewService;
import com.onlinefood.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

public class ReviewResourceTest {

	@InjectMocks
	private ReviewResource reviewResource;

	@Mock
	private FoodService foodService;

	@Mock
	private UserService userService;

	@Mock
	private ReviewService reviewService;

	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	// ----------- addReview Tests -----------

	@Test
	public void testAddReview_MissingInput() {
		AddReviewRequest request = new AddReviewRequest(); // all fields default

		ResponseEntity<CommonApiResponse> response = reviewResource.addReview(request);

		assertFalse(response.getBody().isSuccess());
		assertEquals("missing input", response.getBody().getResponseMessage());
	}

	@Test
	public void testAddReview_UserNotFound() {
		AddReviewRequest request = new AddReviewRequest();
		request.setUserId(1);
		request.setFoodId(1);
		request.setStar(5);
		request.setReview("Good food");

		when(userService.getUserById(1)).thenReturn(null);

		ResponseEntity<CommonApiResponse> response = reviewResource.addReview(request);

		assertFalse(response.getBody().isSuccess());
		assertEquals("user not found", response.getBody().getResponseMessage());
	}

	@Test
	public void testAddReview_FoodNotFound() {
		AddReviewRequest request = new AddReviewRequest();
		request.setUserId(1);
		request.setFoodId(1);
		request.setStar(5);
		request.setReview("Good food");

		when(userService.getUserById(1)).thenReturn(new User());
		when(foodService.getFoodById(1)).thenReturn(null);

		ResponseEntity<CommonApiResponse> response = reviewResource.addReview(request);

		assertFalse(response.getBody().isSuccess());
		assertEquals("food not found", response.getBody().getResponseMessage());
	}

	@Test
	public void testAddReview_SaveFailed() {
		AddReviewRequest request = new AddReviewRequest();
		request.setUserId(1);
		request.setFoodId(1);
		request.setStar(5);
		request.setReview("Nice!");

		when(userService.getUserById(1)).thenReturn(new User());
		when(foodService.getFoodById(1)).thenReturn(new Food());
		when(reviewService.addReview(any(Review.class))).thenReturn(null);

		assertThrows(ReviewSaveFailedException.class, () -> reviewResource.addReview(request));
	}

	@Test
	public void testAddReview_Success() {
		AddReviewRequest request = new AddReviewRequest();
		request.setUserId(1);
		request.setFoodId(1);
		request.setStar(4);
		request.setReview("Tasty!");

		when(userService.getUserById(1)).thenReturn(new User());
		when(foodService.getFoodById(1)).thenReturn(new Food());
		when(reviewService.addReview(any(Review.class))).thenReturn(new Review());

		ResponseEntity<CommonApiResponse> response = reviewResource.addReview(request);

		assertTrue(response.getBody().isSuccess());
		assertEquals("food review added successful", response.getBody().getResponseMessage());
	}

	// ----------- fetchFoodReviews Tests -----------

	@Test
	public void testFetchFoodReviews_MissingId() {
		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchFoodReviews(0);

		assertFalse(response.getBody().isSuccess());
		assertEquals("food id missing", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchFoodReviews_FoodNotFound() {
		when(foodService.getFoodById(1)).thenReturn(null);

		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchFoodReviews(1);

		assertFalse(response.getBody().isSuccess());
		assertEquals("food not found", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchFoodReviews_NoReviews() {
		when(foodService.getFoodById(1)).thenReturn(new Food());
		when(reviewService.fetchFoodReviews(anyList())).thenReturn(Collections.emptyList());

		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchFoodReviews(1);

		assertFalse(response.getBody().isSuccess());
		assertEquals("No food reviews yet", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchFoodReviews_WithReviews() {
		Review r1 = new Review();
		r1.setStar(4);
		Review r2 = new Review();
		r2.setStar(5);

		when(foodService.getFoodById(1)).thenReturn(new Food());
		when(reviewService.fetchFoodReviews(anyList())).thenReturn(Arrays.asList(r1, r2));

		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchFoodReviews(1);

		assertTrue(response.getBody().isSuccess());
		assertEquals(4.5, response.getBody().getAverageRating());
		assertEquals(2, response.getBody().getReviews().size());
	}

	// ----------- fetchRestaurantFoodReviews Tests -----------

	@Test
	public void testFetchRestaurantFoodReviews_MissingSellerId() {
		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchRestaurantFoodReviews(0);

		assertFalse(response.getBody().isSuccess());
		assertEquals("seller id missing", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchRestaurantFoodReviews_SellerNotFound() {
		when(userService.getUserById(1)).thenReturn(null);

		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchRestaurantFoodReviews(1);

		assertFalse(response.getBody().isSuccess());
		assertEquals("seller not found", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchRestaurantFoodReviews_NoReviews() {
		when(userService.getUserById(1)).thenReturn(new User());
		when(reviewService.fetchRestaurantFoodReview(any(User.class))).thenReturn(Collections.emptyList());

		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchRestaurantFoodReviews(1);

		assertFalse(response.getBody().isSuccess());
		assertEquals("No food reviews yet", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchRestaurantFoodReviews_WithReviews() {
		Review r1 = new Review();
		r1.setStar(3);
		Review r2 = new Review();
		r2.setStar(4);
		List<Review> reviewList = Arrays.asList(r1, r2);

		when(userService.getUserById(1)).thenReturn(new User());
		when(reviewService.fetchRestaurantFoodReview(any(User.class))).thenReturn(reviewList);

		ResponseEntity<FoodReviewResponseDto> response = reviewResource.fetchRestaurantFoodReviews(1);

		assertTrue(response.getBody().isSuccess());
		assertEquals(2, response.getBody().getReviews().size());
	}
}
