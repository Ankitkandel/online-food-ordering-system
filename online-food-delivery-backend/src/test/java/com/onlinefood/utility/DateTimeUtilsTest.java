package com.onlinefood.utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class DateTimeUtilsTest {

	@Test
	void testGetProperDateTimeFormatFromEpochTime() {
		// Given epoch time for 2024-01-01 12:30:45 in system default timezone
		// You might need to adjust expected value based on your system's timezone

		// Convert a known LocalDateTime to epoch millis
		LocalDateTime localDateTime = LocalDateTime.of(2024, 1, 1, 12, 30, 45);
		long epochMillis = localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

		String epochString = String.valueOf(epochMillis);
		String formattedDateTime = DateTimeUtils.getProperDateTimeFormatFromEpochTime(epochString);

		// Expected format: "yyyy-MM-dd HH:mm:ss"
		String expected = "2024-01-01 12:30:45";

		assertEquals(expected, formattedDateTime);
	}

	@Test
	void testFormatWithCurrentTimestamp() {
		String epochString = String.valueOf(System.currentTimeMillis());
		String formattedDateTime = DateTimeUtils.getProperDateTimeFormatFromEpochTime(epochString);

		// Just check format pattern — not the actual value (which is dynamic)
		assertTrue(formattedDateTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
				"Formatted date time should match pattern yyyy-MM-dd HH:mm:ss");
	}
}
