package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.*;

import com.onlinefood.dao.UserDao;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;
import com.onlinefood.utility.Constants.UserRole;
import com.onlinefood.utility.Constants.UserStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        restaurant = new Restaurant();
        restaurant.setId(101);
        restaurant.setName("Foodie's Paradise");

        user = new User();
        user.setId(1);
        user.setFirstName("Alice");
        user.setLastName("Wonderland");
        user.setEmailId("alice@example.com");
        user.setPassword("password123");
        user.setPhoneNo("9999999999");
        user.setRole(UserRole.ROLE_CUSTOMER.value());
        user.setStatus(UserStatus.ACTIVE.value());
        user.setWalletAmount(BigDecimal.valueOf(500));
        user.setRestaurant(restaurant);
    }

    @Test
    void testAddUser() {
        when(userDao.save(user)).thenReturn(user);

        User result = userService.addUser(user);

        assertNotNull(result);
        assertEquals("Alice", result.getFirstName());
        verify(userDao, times(1)).save(user);
    }

    @Test
    void testUpdateUser() {
        when(userDao.save(user)).thenReturn(user);

        User result = userService.updateUser(user);

        assertEquals("Wonderland", result.getLastName());
        verify(userDao, times(1)).save(user);
    }

    @Test
    void testGetUserByEmailAndStatus() {
        when(userDao.findByEmailIdAndStatus("alice@example.com", UserStatus.ACTIVE.value())).thenReturn(user);

        User result = userService.getUserByEmailAndStatus("alice@example.com", UserStatus.ACTIVE.value());

        assertEquals("Alice", result.getFirstName());
        verify(userDao).findByEmailIdAndStatus("alice@example.com", UserStatus.ACTIVE.value());
    }

    @Test
    void testGetUserByEmailId() {
        when(userDao.findByEmailId("alice@example.com")).thenReturn(user);

        User result = userService.getUserByEmailid("alice@example.com");

        assertEquals(UserRole.ROLE_CUSTOMER.value(), result.getRole());
        verify(userDao).findByEmailId("alice@example.com");
    }

    @Test
    void testGetUserByRole() {
        List<User> users = List.of(user);
        when(userDao.findByRole(UserRole.ROLE_CUSTOMER.value())).thenReturn(users);

        List<User> result = userService.getUserByRole(UserRole.ROLE_CUSTOMER.value());

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getFirstName());
        verify(userDao).findByRole(UserRole.ROLE_CUSTOMER.value());
    }

    @Test
    void testGetUserById() {
        when(userDao.findById(1)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1);

        assertEquals("9999999999", result.getPhoneNo());
        verify(userDao).findById(1);
    }

    @Test
    void testGetUserByRestaurantAndRoleAndStatusIn() {
        List<User> users = List.of(user);
        List<String> statuses = List.of(UserStatus.ACTIVE.value(), "pending");

        when(userDao.findByRestaurantAndRoleAndStatusIn(restaurant, UserRole.ROLE_CUSTOMER.value(), statuses)).thenReturn(users);

        List<User> result = userService.getUserByRestaurantAndRoleAndStatusIn(restaurant, UserRole.ROLE_CUSTOMER.value(), statuses);

        assertEquals(1, result.size());
        verify(userDao).findByRestaurantAndRoleAndStatusIn(restaurant, UserRole.ROLE_CUSTOMER.value(), statuses);
    }

    @Test
    void testGetUserByEmailIdAndRoleAndStatus() {
        when(userDao.findByEmailIdAndRoleAndStatus("alice@example.com", UserRole.ROLE_CUSTOMER.value(), UserStatus.ACTIVE.value())).thenReturn(user);

        User result = userService.getUserByEmailIdAndRoleAndStatus("alice@example.com", UserRole.ROLE_CUSTOMER.value(), UserStatus.ACTIVE.value());

        assertNotNull(result);
        assertEquals("Alice", result.getFirstName());
        verify(userDao).findByEmailIdAndRoleAndStatus("alice@example.com", UserRole.ROLE_CUSTOMER.value(), UserStatus.ACTIVE.value());
    }

    @Test
    void testUpdateAllUser() {
        List<User> users = List.of(user);

        when(userDao.saveAll(users)).thenReturn(users);

        List<User> result = userService.updateAllUser(users);

        assertEquals(1, result.size());
        verify(userDao).saveAll(users);
    }

    @Test
    void testGetUserByRoleAndStatus() {
        List<User> users = List.of(user);
        when(userDao.findByRoleAndStatus(UserRole.ROLE_CUSTOMER.value(), UserStatus.ACTIVE.value())).thenReturn(users);

        List<User> result = userService.getUserByRoleAndStatus(UserRole.ROLE_CUSTOMER.value(), UserStatus.ACTIVE.value());

        assertEquals(1, result.size());
        verify(userDao).findByRoleAndStatus(UserRole.ROLE_CUSTOMER.value(), UserStatus.ACTIVE.value());
    }
}

