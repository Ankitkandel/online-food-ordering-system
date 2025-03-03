package com.onlinefood.service;

import java.util.List;

import com.onlinefood.entity.Category;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;

public interface FoodService {

	Food addFood(Food food);

	Food updateFood(Food food);

	Food getFoodById(int foodId);

	Long countByStatusIn(List<String> status);

	Long countByStatusInAndRestaurant(List<String> status, User restaurant);

	List<Food> getAllFoodByStatusIn(List<String> status);

	List<Food> getAllFoodByRestaurantAndStatusIn(Restaurant restaurant, List<String> status);

	List<Food> getAllFoodByCategoryAndStatusIn(Category category, List<String> status);

	List<Food> getAllFoodByRestaurantAndCategoryAndStatusIn(Restaurant restaurant, Category category,
			List<String> status);

	List<Food> updateAllFood(List<Food> foods);

	List<Food> searchFoodNameAndStatusIn(String foodName, List<String> status);

	List<Food> searchFoodNameAndRestaurantAndStatusIn(String foodName, Restaurant restaurant, List<String> status);

}
