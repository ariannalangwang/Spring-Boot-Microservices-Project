package com.microservices.account.service;

import com.microservices.account.dto.LoginRequest;
import com.microservices.account.dto.LoginResponse;
import com.microservices.account.dto.UserDto;

public interface UserService {
    
    UserDto createUser(UserDto userDto);
    
    UserDto updateUser(Long userId, UserDto userDto);
    
    UserDto getUserById(Long userId);
    
    void deleteUser(Long userId);
    
    LoginResponse authenticateUser(LoginRequest loginRequest);
    
    UserDto getUserByEmail(String email);
    
    Long getUserIdByEmail(String email);
} 