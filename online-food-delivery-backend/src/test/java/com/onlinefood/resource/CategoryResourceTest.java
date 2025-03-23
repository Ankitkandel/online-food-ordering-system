package com.onlinefood.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.OK;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.onlinefood.dto.CategoryResponseDto;
import com.onlinefood.dto.CommonApiResponse;
import com.onlinefood.entity.Category;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.service.CategoryService;
import com.onlinefood.service.FoodService;
import com.onlinefood.service.RestaurantService;
import com.onlinefood.utility.Constants.CategoryStatus;
import com.onlinefood.utility.Constants.LocationStatus;

public class CategoryResourceTest {

	@InjectMocks
	private CategoryResource categoryResource;

	@Mock
	private CategoryService categoryService;

	@Mock
	private FoodService foodService;

	@Mock
	private RestaurantService restaurantService;

	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	// Test Add Category
	@Test
	public void testAddCategorySuccess() {
		Category category = new Category();
		category.setName("Biryani");
		category.setRestaurantId(1);

		Restaurant restaurant = new Restaurant();
		restaurant.setId(1);

		when(restaurantService.getById(1)).thenReturn(restaurant);
		when(categoryService.addCategory(any(Category.class))).thenAnswer(i -> i.getArgument(0));

		ResponseEntity<CommonApiResponse> response = categoryResource.addCategory(category);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Category Added Successful", response.getBody().getResponseMessage());
	}

	@Test
	public void testAddCategory_MissingInput() {
		Category category = new Category(); // No restaurantId

		ResponseEntity<CommonApiResponse> response = categoryResource.addCategory(category);

		assertEquals(BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("missing input", response.getBody().getResponseMessage());
	}

	// Test Update Category
	@Test
	public void testUpdateCategorySuccess() {
		Category existing = new Category();
		existing.setId(1);
		existing.setName("Old");

		Category update = new Category();
		update.setId(1);
		update.setName("Updated");
		update.setDescription("desc");

		when(categoryService.getCategoryById(1)).thenReturn(existing);
		when(categoryService.updateCategory(any(Category.class))).thenAnswer(i -> i.getArgument(0));

		ResponseEntity<CommonApiResponse> response = categoryResource.updateCategory(update);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals("Category Updated Successful", response.getBody().getResponseMessage());
	}

	@Test
	public void testUpdateCategory_MissingId() {
		Category update = new Category(); // id not set

		ResponseEntity<CommonApiResponse> response = categoryResource.updateCategory(update);

		assertEquals(BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("missing category Id", response.getBody().getResponseMessage());
	}

	// Test Fetch All Categories
	@Test
	public void testFetchAllCategory() {
		Category c = new Category();
		c.setId(1);
		c.setName("Biryani");

		when(categoryService.getCategoriesByStatusIn(Arrays.asList(CategoryStatus.ACTIVE.value())))
				.thenReturn(Arrays.asList(c));

		ResponseEntity<CategoryResponseDto> response = categoryResource.fetchAllCategory();

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getCategories().size());
	}

	@Test
	public void testFetchAllCategory_Empty() {
		when(categoryService.getCategoriesByStatusIn(Arrays.asList(CategoryStatus.ACTIVE.value())))
				.thenReturn(Collections.emptyList());

		ResponseEntity<CategoryResponseDto> response = categoryResource.fetchAllCategory();

		assertEquals(OK, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("No Categories found", response.getBody().getResponseMessage());
	}

	// Test Delete Category
	@Test
	public void testDeleteCategorySuccess() {
		Category category = new Category();
		category.setId(1);

		Food food = new Food();
		food.setId(1);

		when(categoryService.getCategoryById(1)).thenReturn(category);
		when(foodService.getAllFoodByCategoryAndStatusIn(eq(category), anyList())).thenReturn(Arrays.asList(food));
		when(categoryService.updateCategory(any(Category.class))).thenReturn(category);
		when(foodService.updateAllFood(anyList())).thenReturn(Arrays.asList(food));

		ResponseEntity<CommonApiResponse> response = categoryResource.deleteCategory(1);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
	}

	@Test
	public void testDeleteCategory_CategoryNotFound() {
		when(categoryService.getCategoryById(1)).thenReturn(null);

		ResponseEntity<CommonApiResponse> response = categoryResource.deleteCategory(1);

		assertEquals(INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("category not found", response.getBody().getResponseMessage());
	}

	// Test Fetch by Restaurant
	@Test
	public void testFetchAllCategoryByRestaurant() {
		Restaurant restaurant = new Restaurant();
		restaurant.setId(1);

		Category category = new Category();
		category.setId(1);
		category.setName("Veg");

		when(restaurantService.getById(1)).thenReturn(restaurant);
		when(categoryService.getCategoryByRestaurantAndStatus(restaurant, LocationStatus.ACTIVE.value()))
				.thenReturn(Arrays.asList(category));

		ResponseEntity<CategoryResponseDto> response = categoryResource.fetchAllCategoryByRestaurant(1);

		assertEquals(OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(1, response.getBody().getCategories().size());
	}

	@Test
	public void testFetchAllCategoryByRestaurant_MissingId() {
		ResponseEntity<CategoryResponseDto> response = categoryResource.fetchAllCategoryByRestaurant(0);

		assertEquals(BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("Restaurant Id missing", response.getBody().getResponseMessage());
	}

	@Test
	public void testFetchAllCategoryByRestaurant_NotFound() {
		when(restaurantService.getById(5)).thenReturn(null);

		ResponseEntity<CategoryResponseDto> response = categoryResource.fetchAllCategoryByRestaurant(5);

		assertEquals(BAD_REQUEST, response.getStatusCode());
		assertFalse(response.getBody().isSuccess());
		assertEquals("Restaurant not found", response.getBody().getResponseMessage());
	}
}
