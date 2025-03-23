package com.onlinefood.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import com.onlinefood.dto.*;
import com.onlinefood.entity.*;
import com.onlinefood.service.*;
import com.onlinefood.utility.Constants.FoodStatus;

public class FoodResourceTest {

	@InjectMocks
	private FoodResource foodResource;

	@Mock
	private FoodService foodService;

	@Mock
	private CategoryService categoryService;

	@Mock
	private StorageService storageService;

	@Mock
	private RestaurantService restaurantService;

	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	public void testAddFood_Success() {
		FoodAddRequest request = new FoodAddRequest();
		request.setName("Pizza");
		request.setDescription("Cheesy Pizza");
		request.setPrice(BigDecimal.valueOf(200));
		request.setCategoryId(1);
		request.setRestaurantId(1);
		request.setImage1(new MockMultipartFile("img1", "pizza1.jpg", "image/jpeg", "test".getBytes()));
		request.setImage2(new MockMultipartFile("img2", "pizza2.jpg", "image/jpeg", "test".getBytes()));
		request.setImage3(new MockMultipartFile("img3", "pizza3.jpg", "image/jpeg", "test".getBytes()));

		Restaurant restaurant = new Restaurant();
		restaurant.setId(1);
		Category category = new Category();
		category.setId(1);

		when(restaurantService.getById(1)).thenReturn(restaurant);
		when(categoryService.getCategoryById(1)).thenReturn(category);
		when(storageService.store(any())).thenReturn("stored.jpg");
		when(foodService.addFood(any(Food.class))).thenReturn(new Food());

		ResponseEntity<CommonApiResponse> response = foodResource.addFood(request);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Food added successful", response.getBody().getResponseMessage());
	}

	@Test
	public void testUpdateFoodDetail_Success() {
		FoodDetailUpdateRequest request = new FoodDetailUpdateRequest();
		request.setId(1);
		request.setName("Burger");
		request.setDescription("Updated desc");
		request.setPrice(BigDecimal.valueOf(99));
		request.setCategoryId(2);

		Food existingFood = new Food();
		existingFood.setId(1);
		existingFood.setCategory(new Category());

		when(foodService.getFoodById(1)).thenReturn(existingFood);
		when(categoryService.getCategoryById(2)).thenReturn(new Category());
		when(foodService.updateFood(any(Food.class))).thenReturn(existingFood);

		ResponseEntity<CommonApiResponse> response = foodResource.updateFoodDetail(request);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Food added successful", response.getBody().getResponseMessage());
	}

	@Test
	public void testUpdateFoodImage_Success() {
		FoodAddRequest request = new FoodAddRequest();
		request.setId(1);
		request.setImage1(new MockMultipartFile("img1", "1.jpg", "image/jpeg", "test".getBytes()));
		request.setImage2(new MockMultipartFile("img2", "2.jpg", "image/jpeg", "test".getBytes()));
		request.setImage3(new MockMultipartFile("img3", "3.jpg", "image/jpeg", "test".getBytes()));

		Food food = new Food();
		food.setImage1("old1.jpg");
		food.setImage2("old2.jpg");
		food.setImage3("old3.jpg");

		when(foodService.getFoodById(1)).thenReturn(food);
		when(storageService.store(any())).thenReturn("new.jpg");
		when(foodService.addFood(any(Food.class))).thenReturn(food);

		ResponseEntity<CommonApiResponse> response = foodResource.updateFoodImage(request);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Food Image Updated Successful", response.getBody().getResponseMessage());

		verify(storageService).delete("old1.jpg");
		verify(storageService).delete("old2.jpg");
		verify(storageService).delete("old3.jpg");
	}

	@Test
	public void testDeleteFood_Success() {
		Food food = new Food();
		food.setId(1);
		food.setRestaurant(new Restaurant());
		food.getRestaurant().setId(10);

		when(foodService.getFoodById(1)).thenReturn(food);
		when(foodService.updateFood(any(Food.class))).thenReturn(food);

		ResponseEntity<CommonApiResponse> response = foodResource.deleteFood(1, 10);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Food Deleted Successful", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchAllFoods_Success() {
		Food food1 = new Food();
		food1.setId(1);
		food1.setName("Pizza");
		List<Food> foods = Arrays.asList(food1);

		when(foodService.getAllFoodByStatusIn(Arrays.asList(FoodStatus.ACTIVE.value()))).thenReturn(foods);

		ResponseEntity<FoodResponseDto> response = foodResource.fetchAllFoods();

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getFoods().size());
	}
}
