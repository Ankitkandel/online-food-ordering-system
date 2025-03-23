package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import com.onlinefood.dao.ReviewDao;
import com.onlinefood.entity.Food;
import com.onlinefood.entity.Review;
import com.onlinefood.entity.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class ReviewServiceImplTest {

    @Mock
    private ReviewDao reviewDao;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review review;
    private Food food;
    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = new User();
        user.setId(1);
        user.setFirstName("John");
        user.setLastName("Doe");

        food = new Food();
        food.setId(1);
        food.setName("Burger");

        review = new Review();
        review.setId(1);
        review.setFood(food);
        review.setUser(user);
        review.setStar(4);
        review.setReview("Delicious!");
    }

    @Test
    void testAddReview() {
        when(reviewDao.save(review)).thenReturn(review);

        Review saved = reviewService.addReview(review);

        assertNotNull(saved);
        assertEquals(4, saved.getStar());
        assertEquals("Delicious!", saved.getReview());
        verify(reviewDao, times(1)).save(review);
    }

    @Test
    void testFetchFoodReviews() {
        List<Food> foods = Arrays.asList(food);
        List<Review> reviews = Arrays.asList(review);

        when(reviewDao.findByFoodIn(foods)).thenReturn(reviews);

        List<Review> result = reviewService.fetchFoodReviews(foods);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Burger", result.get(0).getFood().getName());
        verify(reviewDao, times(1)).findByFoodIn(foods);
    }

    @Test
    void testFetchRestaurantFoodReview() {
        List<Review> reviews = Arrays.asList(review);

        when(reviewDao.findAllOrdersByRestaurant(user)).thenReturn(reviews);

        List<Review> result = reviewService.fetchRestaurantFoodReview(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getUser().getFirstName());
        verify(reviewDao, times(1)).findAllOrdersByRestaurant(user);
    }
}
