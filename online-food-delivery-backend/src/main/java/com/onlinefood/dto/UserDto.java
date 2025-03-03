package com.onlinefood.dto;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.BeanUtils;

import com.onlinefood.entity.Address;
import com.onlinefood.entity.DeliveryAddress;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.Restaurant;
import com.onlinefood.entity.User;

import lombok.Data;

@Data
public class UserDto {

	private int id;

	private String firstName;

	private String lastName;

	private String emailId;

	private String phoneNo;

	private String role;

	private Address address;

	private Restaurant restaurant;
	
	private Ngo ngo;

	private String status;

	private BigDecimal walletAmount;

	private List<DeliveryAddress> deliveryAddresses;

	public static UserDto toUserDtoEntity(User user) {
		UserDto userDto = new UserDto();
		BeanUtils.copyProperties(user, userDto, "seller");
		return userDto;
	}

}
