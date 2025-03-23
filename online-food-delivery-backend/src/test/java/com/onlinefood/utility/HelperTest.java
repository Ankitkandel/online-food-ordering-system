package com.onlinefood.utility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HelperTest {

	@Test
	void testGenerateOrderIdLengthAndCharacters() {
		String orderId = Helper.generateOrderId();

		// Assert the length is exactly 16
		assertEquals(16, orderId.length(), "Order ID should be 16 characters long");

		// Assert all characters are uppercase alphanumeric
		assertTrue(orderId.matches("^[A-Z0-9]{16}$"), "Order ID should contain only uppercase alphanumeric characters");
	}

	@Test
	void testGenerateOrderIdUniqueness() {
		String orderId1 = Helper.generateOrderId();
		String orderId2 = Helper.generateOrderId();

		// Assert that two generated order IDs are not the same
		assertNotEquals(orderId1, orderId2, "Two generated order IDs should not be the same (highly unlikely)");
	}
}
