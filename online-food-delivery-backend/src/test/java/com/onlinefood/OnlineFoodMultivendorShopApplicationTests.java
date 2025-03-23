package com.onlinefood;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.onlinefood.entity.User;
import com.onlinefood.service.UserService;
import com.onlinefood.utility.Constants.UserRole;
import com.onlinefood.utility.Constants.UserStatus;

@SpringBootTest
@ExtendWith(SpringExtension.class)
class OnlineFoodMultivendorShopApplicationTests {

	@Mock
	private UserService userService;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private OnlineFoodMultivendorShopApplication app;

	@Test
	void shouldCreateDefaultAdminIfNotExists() throws Exception {
		// Arrange
		String email = "demo.admin@demo.com";
		String role = UserRole.ROLE_ADMIN.value();
		String status = UserStatus.ACTIVE.value();
		String rawPassword = "123456";
		String encodedPassword = "encoded_123456";

		when(userService.getUserByEmailIdAndRoleAndStatus(email, role, status)).thenReturn(null);
		when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

		// Act
		app.run();

		// Assert
		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
		verify(userService, times(1)).addUser(userCaptor.capture());

		User savedUser = userCaptor.getValue();
		assert savedUser.getEmailId().equals(email);
		assert savedUser.getPassword().equals(encodedPassword);
		assert savedUser.getRole().equals(role);
		assert savedUser.getStatus().equals(status);
	}

	@Test
	void shouldNotCreateAdminIfExists() throws Exception {
		// Arrange
		User existingAdmin = new User();
		existingAdmin.setEmailId("demo.admin@demo.com");
		existingAdmin.setRole(UserRole.ROLE_ADMIN.value());
		existingAdmin.setStatus(UserStatus.ACTIVE.value());

		when(userService.getUserByEmailIdAndRoleAndStatus(existingAdmin.getEmailId(), existingAdmin.getRole(),
				existingAdmin.getStatus())).thenReturn(existingAdmin);

		// Act
		app.run();

		// Assert
		verify(userService, never()).addUser(any());
	}
}
