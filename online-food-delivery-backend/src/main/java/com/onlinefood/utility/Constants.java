package com.onlinefood.utility;

public class Constants {

	public enum UserRole {
		ROLE_CUSTOMER("Customer"), ROLE_ADMIN("Admin"), ROLE_RESTAURANT("Restaurant"), ROLE_DELIVERY("Delivery"),
		ROLE_NOG("Ngo");

		private String role;

		private UserRole(String role) {
			this.role = role;
		}

		public String value() {
			return this.role;
		}
	}

	public enum UserStatus {
		ACTIVE("Active"), DEACTIVATED("Deactivated");

		private String status;

		private UserStatus(String status) {
			this.status = status;
		}

		public String value() {
			return this.status;
		}
	}

	public enum DeliveryStatus {
		CANCELLED("Cancelled"), DELIVERED("Delivered"), ON_THE_WAY("On the Way"), PENDING("Pending"),
		PROCESSING("Processing");

		private String status;

		private DeliveryStatus(String status) {
			this.status = status;
		}

		public String value() {
			return this.status;
		}

	}

	public enum DeliveryTime {
		MORNING("Morning"), AFTERNOON("Afternoon"), EVENING("Evening"), NIGHT("Night"), DEFAULT("");

		private String time;

		private DeliveryTime(String time) {
			this.time = time;
		}

		public String value() {
			return this.time;
		}

	}

	public enum IsDeliveryAssigned {
		YES("Yes"), NO("No");

		private String isDeliveryAssigned;

		private IsDeliveryAssigned(String isDeliveryAssigned) {
			this.isDeliveryAssigned = isDeliveryAssigned;
		}

		public String value() {
			return this.isDeliveryAssigned;
		}

	}

	public enum CategoryStatus {
		ACTIVE("Active"), DEACTIVATED("Deactivated");

		private String status;

		private CategoryStatus(String status) {
			this.status = status;
		}

		public String value() {
			return this.status;
		}
	}

	public enum FoodStatus {
		ACTIVE("Active"), DEACTIVATED("Deactivated");

		private String status;

		private FoodStatus(String status) {
			this.status = status;
		}

		public String value() {
			return this.status;
		}
	}

	public enum LocationStatus {
		ACTIVE("Active"), DEACTIVATED("Deactivated"), PENDING("Pending");

		private String status;

		private LocationStatus(String status) {
			this.status = status;
		}

		public String value() {
			return this.status;
		}
	}

	public enum PayPalTransactionType {
		AUTHORIZE("Authorize"), PAYMENT("Payment");

		private String type;

		private PayPalTransactionType(String type) {
			this.type = type;
		}

		public String value() {
			return this.type;
		}
	}

	public enum PayPalTransactionStatus {
		SUCCESS("Sucess"), FAILED("Failed");

		private String status;

		private PayPalTransactionStatus(String status) {
			this.status = status;
		}

		public String value() {
			return this.status;
		}
	}

	public enum DonatedFoodStatus {
		AVAILABLE("Available"), COLLECTED("Collected");

		private String status;

		private DonatedFoodStatus(String status) {
			this.status = status;
		}

		public String value() {
			return this.status;
		}
	}

}
