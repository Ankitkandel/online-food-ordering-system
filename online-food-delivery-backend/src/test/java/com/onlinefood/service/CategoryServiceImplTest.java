package com.onlinefood.service;

import com.onlinefood.dao.CategoryDao;
import com.onlinefood.entity.Category;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.utility.Constants.CategoryStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

	@Mock
	private CategoryDao categoryDao;

	@InjectMocks
	private CategoryServiceImpl categoryService;

	private Category category;
	private Restaurant restaurant;

	@BeforeEach
	void setUp() {
		restaurant = new Restaurant();
		restaurant.setId(1);
		restaurant.setName("Tasty Treats");

		category = new Category();
		category.setId(1);
		category.setName("Starters");
		category.setDescription("Delicious starters");
		category.setRestaurant(restaurant);
		category.setStatus(CategoryStatus.ACTIVE.value());
	}

	@Test
	void testAddCategory() {
		when(categoryDao.save(category)).thenReturn(category);

		Category result = categoryService.addCategory(category);

		assertNotNull(result);
		assertEquals("Starters", result.getName());
		verify(categoryDao, times(1)).save(category);
	}

	@Test
	void testUpdateCategory() {
		when(categoryDao.save(category)).thenReturn(category);

		Category result = categoryService.updateCategory(category);

		assertEquals(category.getDescription(), result.getDescription());
		verify(categoryDao, times(1)).save(category);
	}

	@Test
	void testGetCategoryById_Found() {
		when(categoryDao.findById(1)).thenReturn(Optional.of(category));

		Category result = categoryService.getCategoryById(1);

		assertNotNull(result);
		assertEquals(1, result.getId());
		verify(categoryDao, times(1)).findById(1);
	}

	@Test
	void testGetCategoryById_NotFound() {
		when(categoryDao.findById(99)).thenReturn(Optional.empty());

		Category result = categoryService.getCategoryById(99);

		assertNull(result);
		verify(categoryDao, times(1)).findById(99);
	}

	@Test
	void testGetCategoriesByStatusIn() {
		List<String> statusList = Arrays.asList(CategoryStatus.ACTIVE.value());
		List<Category> categories = Arrays.asList(category);
		when(categoryDao.findByStatusIn(statusList)).thenReturn(categories);

		List<Category> result = categoryService.getCategoriesByStatusIn(statusList);

		assertEquals(1, result.size());
		verify(categoryDao, times(1)).findByStatusIn(statusList);
	}

	@Test
	void testGetCategoryByRestaurantAndStatus() {
		List<Category> categories = Arrays.asList(category);
		when(categoryDao.findByRestaurantAndStatus(restaurant, CategoryStatus.ACTIVE.value())).thenReturn(categories);

		List<Category> result = categoryService.getCategoryByRestaurantAndStatus(restaurant,
				CategoryStatus.ACTIVE.value());

		assertEquals(1, result.size());
		assertEquals("Starters", result.get(0).getName());
		verify(categoryDao, times(1)).findByRestaurantAndStatus(restaurant, CategoryStatus.ACTIVE.value());
	}
}
