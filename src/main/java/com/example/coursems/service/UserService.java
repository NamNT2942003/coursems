package com.example.coursems.service;

import com.example.coursems.dto.request.UserRegisterRequest;
import com.example.coursems.dto.response.UserRegisterResponse;

public interface UserService {
    public UserRegisterResponse registerUser(UserRegisterRequest request);

}
