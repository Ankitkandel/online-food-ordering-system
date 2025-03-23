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

import com.onlinefood.dao.NgoDao;
import com.onlinefood.entity.Location;
import com.onlinefood.entity.Ngo;
import com.onlinefood.entity.User;
import com.onlinefood.utility.Constants.LocationStatus;

@ExtendWith(MockitoExtension.class)
public class NgoServiceImplTest {

    @Mock
    private NgoDao ngoDao;

    @InjectMocks
    private NgoServiceImpl ngoService;

    private Ngo ngo;

    @BeforeEach
    void setUp() {
        Location location = new Location();
        location.setId(1);
        location.setCity("Delhi");

        User manager = new User();
        manager.setId(10);
        manager.setFirstName("John");

        ngo = new Ngo();
        ngo.setId(1);
        ngo.setName("Helping Hands");
        ngo.setAddress("123 Street, Delhi");
        ngo.setLocation(location);
        ngo.setImage("image.jpg");
        ngo.setNgoContact("9876543210");
        ngo.setEmailId("help@ngo.org");
        ngo.setLatitude(28.6139);
        ngo.setLongitude(77.2090);
        ngo.setStatus(LocationStatus.ACTIVE.value());
        ngo.setDescription("NGO working for food distribution");
        ngo.setNgo_manager(manager);
    }

    @Test
    void testAddNgo() {
        when(ngoDao.save(ngo)).thenReturn(ngo);

        Ngo result = ngoService.addNgo(ngo);

        assertNotNull(result);
        assertEquals("Helping Hands", result.getName());
        verify(ngoDao, times(1)).save(ngo);
    }

    @Test
    void testGetById_Found() {
        when(ngoDao.findById(1)).thenReturn(Optional.of(ngo));

        Ngo result = ngoService.getById(1);

        assertNotNull(result);
        assertEquals("Helping Hands", result.getName());
        verify(ngoDao).findById(1);
    }

    @Test
    void testGetById_NotFound() {
        when(ngoDao.findById(99)).thenReturn(Optional.empty());

        Ngo result = ngoService.getById(99);

        assertNull(result);
        verify(ngoDao).findById(99);
    }

    @Test
    void testGetByStatus_Found() {
        List<Ngo> ngos = List.of(ngo);
        when(ngoDao.findByStatus(LocationStatus.ACTIVE.value())).thenReturn(ngos);

        List<Ngo> result = ngoService.getByStatus(LocationStatus.ACTIVE.value());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Helping Hands", result.get(0).getName());
        verify(ngoDao).findByStatus(LocationStatus.ACTIVE.value());
    }

    @Test
    void testGetByStatus_Empty() {
        when(ngoDao.findByStatus(LocationStatus.ACTIVE.value())).thenReturn(Collections.emptyList());

        List<Ngo> result = ngoService.getByStatus(LocationStatus.ACTIVE.value());

        assertTrue(result.isEmpty());
        verify(ngoDao).findByStatus(LocationStatus.ACTIVE.value());
    }
}

