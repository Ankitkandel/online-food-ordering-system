package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.onlinefood.dao.FoodDao;
import com.onlinefood.entity.Category;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.utility.Constants.CategoryStatus;
import com.onlinefood.utility.Constants.FoodStatus;

@ExtendWith(MockitoExtension.class)
public class FoodServiceImplTest {

    @Mock
    private FoodDao foodDao;

    @InjectMocks
    private FoodServiceImpl foodService;

    private Food food;
    private Restaurant restaurant;
    private Category category;
    private User manager;

    @BeforeEach
    void setUp() {
        manager = new User();
        manager.setId(1);
        manager.setFirstName("John");

        restaurant = new Restaurant();
        restaurant.setId(1);
        restaurant.setName("Tasty Bites");
        restaurant.setManager(manager);

        category = new Category();
        category.setId(1);
        category.setName("Starters");
        category.setRestaurant(restaurant);
        category.setStatus(CategoryStatus.ACTIVE.value());

        food = new Food();
        food.setId(1);
        food.setName("Spring Rolls");
        food.setDescription("Crispy rolls");
        food.setPrice(new BigDecimal("5.99"));
        food.setCategory(category);
        food.setRestaurant(restaurant);
        food.setStatus(FoodStatus.ACTIVE.value());
    }

    @Test
    void testAddFood() {
        when(foodDao.save(food)).thenReturn(food);
        Food result = foodService.addFood(food);
        assertNotNull(result);
        assertEquals("Spring Rolls", result.getName());
    }

    @Test
    void testUpdateFood() {
        when(foodDao.save(food)).thenReturn(food);
        Food result = foodService.updateFood(food);
        assertEquals(food, result);
    }

    @Test
    void testGetFoodById_Found() {
        when(foodDao.findById(1)).thenReturn(Optional.of(food));
        Food result = foodService.getFoodById(1);
        assertNotNull(result);
    }

    @Test
    void testGetFoodById_NotFound() {
        when(foodDao.findById(2)).thenReturn(Optional.empty());
        Food result = foodService.getFoodById(2);
        assertNull(result);
    }

    @Test
    void testCountByStatusIn() {
        when(foodDao.countByStatusIn(List.of(FoodStatus.ACTIVE.value()))).thenReturn(3L);
        Long count = foodService.countByStatusIn(List.of(FoodStatus.ACTIVE.value()));
        assertEquals(3L, count);
    }

    @Test
    void testCountByStatusInAndRestaurant() {
        when(foodDao.countByStatusInAndRestaurant(List.of(FoodStatus.ACTIVE.value()), manager)).thenReturn(2L);
        Long count = foodService.countByStatusInAndRestaurant(List.of(FoodStatus.ACTIVE.value()), manager);
        assertEquals(2L, count);
    }

    @Test
    void testGetAllFoodByStatusIn() {
        when(foodDao.findByStatusIn(List.of(FoodStatus.ACTIVE.value()))).thenReturn(List.of(food));
        List<Food> result = foodService.getAllFoodByStatusIn(List.of(FoodStatus.ACTIVE.value()));
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllFoodByRestaurantAndStatusIn() {
        when(foodDao.findByRestaurantAndStatusIn(restaurant, List.of(FoodStatus.ACTIVE.value()))).thenReturn(List.of(food));
        List<Food> result = foodService.getAllFoodByRestaurantAndStatusIn(restaurant, List.of(FoodStatus.ACTIVE.value()));
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllFoodByCategoryAndStatusIn() {
        when(foodDao.findByCategoryAndStatusIn(category, List.of(FoodStatus.ACTIVE.value()))).thenReturn(List.of(food));
        List<Food> result = foodService.getAllFoodByCategoryAndStatusIn(category, List.of(FoodStatus.ACTIVE.value()));
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllFoodByRestaurantAndCategoryAndStatusIn() {
        when(foodDao.findByRestaurantAndCategoryAndAndStatusIn(restaurant, category, List.of(FoodStatus.ACTIVE.value()))).thenReturn(List.of(food));
        List<Food> result = foodService.getAllFoodByRestaurantAndCategoryAndStatusIn(restaurant, category, List.of(FoodStatus.ACTIVE.value()));
        assertEquals(1, result.size());
    }

    @Test
    void testUpdateAllFood() {
        when(foodDao.saveAll(List.of(food))).thenReturn(List.of(food));
        List<Food> result = foodService.updateAllFood(List.of(food));
        assertEquals(1, result.size());
    }

    @Test
    void testSearchFoodNameAndStatusIn() {
        when(foodDao.findByNameContainingIgnoreCaseAndStatusIn("Spring", List.of(FoodStatus.ACTIVE.value()))).thenReturn(List.of(food));
        List<Food> result = foodService.searchFoodNameAndStatusIn("Spring", List.of(FoodStatus.ACTIVE.value()));
        assertEquals(1, result.size());
    }

    @Test
    void testSearchFoodNameAndRestaurantAndStatusIn() {
        when(foodDao.findByNameContainingIgnoreCaseAndRestaurantAndStatusIn("Spring", restaurant, List.of(FoodStatus.ACTIVE.value()))).thenReturn(List.of(food));
        List<Food> result = foodService.searchFoodNameAndRestaurantAndStatusIn("Spring", restaurant, List.of(FoodStatus.ACTIVE.value()));
        assertEquals(1, result.size());
    }
}
