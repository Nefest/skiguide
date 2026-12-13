package com.skiguide.service;

import com.skiguide.entity.Slope;
import com.skiguide.entity.User;
import com.skiguide.repository.SlopeRepository;
import com.skiguide.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SlopeRepository slopeRepository;

    @InjectMocks
    private FavoriteService favoriteService;

    private User user;
    private Slope slope;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setFavorites(new HashSet<>());

        slope = new Slope();
        slope.setId(1L);
        slope.setName("Панорама");

        when(userRepository
                .findWithFavoritesByUsername("testuser"))
                .thenReturn(Optional.of(user));
    }

    @Test
    void shouldAddSlopeToFavorites() {

        when(slopeRepository.findById(1L))
                .thenReturn(Optional.of(slope));

        favoriteService.add("testuser", 1L);

        assertTrue(user.getFavorites().contains(slope));
    }

    @Test
    void shouldRemoveSlopeFromFavorites() {

        user.getFavorites().add(slope);

        favoriteService.remove("testuser", 1L);

        assertTrue(user.getFavorites().isEmpty());
    }

    @Test
    void shouldNotAddDuplicateFavorite() {

        when(slopeRepository.findById(1L))
                .thenReturn(Optional.of(slope));

        favoriteService.add("testuser", 1L);
        favoriteService.add("testuser", 1L);

        assertEquals(1, user.getFavorites().size());
    }

    @Test
    void shouldReturnFavoriteIds() {

        user.getFavorites().add(slope);

        assertTrue(
                favoriteService
                        .findFavoriteIds("testuser")
                        .contains(1L)
        );
    }
}