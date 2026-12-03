package com.example.demo.service;

import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class UserCleaner {

    private final UserRepository userRepository;

    public UserCleaner(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void deleteUser(Long userId) {
        if (userId != null && userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
        }
    }
}
