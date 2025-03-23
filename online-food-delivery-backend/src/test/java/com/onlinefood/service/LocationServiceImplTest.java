package com.onlinefood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.onlinefood.dao.LocationDao;
import com.onlinefood.entity.Location;

@ExtendWith(MockitoExtension.class)
public class LocationServiceImplTest {

    @Mock
    private LocationDao locationDao;

    @InjectMocks
    private LocationServiceImpl locationService;

    private Location location;

    @BeforeEach
    void setUp() {
        location = new Location();
        location.setId(1);
        location.setCity("New York");
        location.setDowntown("Manhattan");
        location.setLatitude(40.7128);
        location.setLongitude(-74.0060);
        location.setStatus("ACTIVE");
    }

    @Test
    void testAddLocation() {
        when(locationDao.save(location)).thenReturn(location);

        Location result = locationService.addLocation(location);

        assertNotNull(result);
        assertEquals("New York", result.getCity());
        verify(locationDao, times(1)).save(location);
    }

    @Test
    void testGetById_Found() {
        when(locationDao.findById(1)).thenReturn(Optional.of(location));

        Location result = locationService.getById(1);

        assertNotNull(result);
        assertEquals("New York", result.getCity());
        verify(locationDao).findById(1);
    }

    @Test
    void testGetById_NotFound() {
        when(locationDao.findById(2)).thenReturn(Optional.empty());

        Location result = locationService.getById(2);

        assertNull(result);
        verify(locationDao).findById(2);
    }

    @Test
    void testGetAllLocationsByStatus() {
        List<Location> locations = List.of(location);
        when(locationDao.findByStatus("ACTIVE")).thenReturn(locations);

        List<Location> result = locationService.getAllLocationsByStatus("ACTIVE");

        assertEquals(1, result.size());
        assertEquals("New York", result.get(0).getCity());
        verify(locationDao).findByStatus("ACTIVE");
    }

    @Test
    void testGetAllLocationsByStatus_Empty() {
        when(locationDao.findByStatus("INACTIVE")).thenReturn(Collections.emptyList());

        List<Location> result = locationService.getAllLocationsByStatus("INACTIVE");

        assertTrue(result.isEmpty());
        verify(locationDao).findByStatus("INACTIVE");
    }
}
