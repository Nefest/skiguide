package com.skiguide.service;

import com.skiguide.entity.Slope;
import com.skiguide.entity.User;
import com.skiguide.repository.UserRepository;
import com.skiguide.repository.SlopeRepository;
import com.skiguide.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FavoriteService {

    private final UserRepository userRepository;
    private final SlopeRepository slopeRepository;

    public FavoriteService(
            UserRepository userRepository,
            SlopeRepository slopeRepository
    ) {
        this.userRepository = userRepository;
        this.slopeRepository = slopeRepository;
    }

    private User getUser(String username) {

        return userRepository
                .findWithFavoritesByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Пользователь не найден"
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Slope> findAll(String username) {

        return getUser(username)
                .getFavorites()
                .stream()
                .sorted(Comparator.comparing(Slope::getName))
                .toList();
    }

    @Transactional
    public void add(String username, Long slopeId) {

        User user = getUser(username);

        Slope slope = slopeRepository.findById(slopeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Трасса не найдена"
                        )
                );

        boolean exists = user.getFavorites()
                .stream()
                .anyMatch(s -> s.getId().equals(slopeId));

        if (!exists) {
            user.getFavorites().add(slope);
            userRepository.save(user);
        }
    }

    @Transactional
    public void remove(String username, Long slopeId) {

        User user = getUser(username);

        user.getFavorites().removeIf(
                slope -> slope.getId().equals(slopeId)
        );

        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Set<Long> findFavoriteIds(String username) {

        return getUser(username)
                .getFavorites()
                .stream()
                .map(Slope::getId)
                .collect(Collectors.toSet());
    }
}