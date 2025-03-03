package com.onlinefood.service;

import java.util.List;

import com.onlinefood.entity.Category;
import com.onlinefood.entity.Restaurant;

public interface CategoryService {

	Category addCategory(Category category);

	Category updateCategory(Category category);

	Category getCategoryById(int category);

	List<Category> getCategoriesByStatusIn(List<String> status);

	List<Category> getCategoryByRestaurantAndStatus(Restaurant restaurant, String status);

}
