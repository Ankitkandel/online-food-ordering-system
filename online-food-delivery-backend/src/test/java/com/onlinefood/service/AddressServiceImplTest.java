package com.onlinefood.service;

import com.onlinefood.dao.AddressDao;
import com.onlinefood.entity.Address;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AddressServiceImplTest {

    @Mock
    private AddressDao addressDao;

    @InjectMocks
    private AddressServiceImpl addressService;

    private Address sampleAddress;

    @BeforeEach
    void setUp() {
        sampleAddress = new Address();
        sampleAddress.setId(1);
        sampleAddress.setStreet("123 Main St");
        sampleAddress.setCity("Metropolis");
    }

    @Test
    void testAddAddress() {
        when(addressDao.save(sampleAddress)).thenReturn(sampleAddress);

        Address savedAddress = addressService.addAddress(sampleAddress);

        assertNotNull(savedAddress);
        assertEquals("123 Main St", savedAddress.getStreet());
        verify(addressDao, times(1)).save(sampleAddress);
    }

    @Test
    void testUpdateAddress() {
        sampleAddress.setCity("Gotham");
        when(addressDao.save(sampleAddress)).thenReturn(sampleAddress);

        Address updated = addressService.updateAddress(sampleAddress);

        assertEquals("Gotham", updated.getCity());
        verify(addressDao, times(1)).save(sampleAddress);
    }

    @Test
    void testGetAddressById_Found() {
        when(addressDao.findById(1)).thenReturn(Optional.of(sampleAddress));

        Address found = addressService.getAddressById(1);

        assertNotNull(found);
        assertEquals("123 Main St", found.getStreet());
        verify(addressDao, times(1)).findById(1);
    }

    @Test
    void testGetAddressById_NotFound() {
        when(addressDao.findById(99)).thenReturn(Optional.empty());

        Address result = addressService.getAddressById(99);

        assertNull(result);
        verify(addressDao, times(1)).findById(99);
    }
}
