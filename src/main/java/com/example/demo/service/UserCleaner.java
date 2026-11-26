package com.example.demo.service;

import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Component;

/** Удаляет учётную запись по id (вынесено отдельно, чтобы StudentService/TeacherService не зависели от UserService). */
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
