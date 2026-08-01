package com.example.coursems.service.impl;

import com.example.coursems.dto.request.UserRegisterRequest;
import com.example.coursems.dto.response.UserRegisterResponse;
import com.example.coursems.entities.User;
import com.example.coursems.exception.DuplicateResourceException;
import com.example.coursems.mapper.UserMapper;
import com.example.coursems.repository.UserRepository;
import com.example.coursems.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserRegisterResponse registerUser(UserRegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username đã tồn tại: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email đã được sử dụng: " + request.getEmail());
        }

        User user = UserMapper.toEntity(request);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        return UserMapper.toRegisterResponse(savedUser);
    }
}
