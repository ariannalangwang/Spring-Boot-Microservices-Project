package com.microservices.account.service;

import com.microservices.account.dto.LoginRequest;
import com.microservices.account.dto.LoginResponse;
import com.microservices.account.dto.UserDto;
import com.microservices.account.entity.Authority;
import com.microservices.account.entity.User;
import com.microservices.account.exception.InvalidCredentialsException;
import com.microservices.account.exception.UserAlreadyExistsException;
import com.microservices.account.exception.UserNotFoundException;
import com.microservices.account.repository.UserRepository;
import com.microservices.account.util.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    public UserServiceImpl(UserRepository userRepository, 
                          PasswordEncoder passwordEncoder, 
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }
    
    @Override
    public UserDto createUser(UserDto userDto) {
        // Check if user already exists
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw UserAlreadyExistsException.forEmail(userDto.getEmail());
        }
        
        // Create new user
        User user = new User();
        user.setEmail(userDto.getEmail());
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setShippingAddress(userDto.getShippingAddress());
        user.setBillingAddress(userDto.getBillingAddress());
        user.setPaymentMethod(userDto.getPaymentMethod());
        
        // Set default authority
        List<Authority> authorities = Arrays.asList(new Authority("ROLE_USER"));
        user.setAuthorities(authorities);
        
        User savedUser = userRepository.save(user);
        return convertToDto(savedUser);
    }
    
    @Override
    public UserDto updateUser(Long userId, UserDto userDto) {
        Optional<User> existingUser = userRepository.findById(userId);
        if (existingUser.isEmpty()) {
            throw new UserNotFoundException(userId);
        }
        
        User user = existingUser.get();
        
        // Update fields if provided
        if (userDto.getFirstName() != null) {
            user.setFirstName(userDto.getFirstName());
        }
        if (userDto.getLastName() != null) {
            user.setLastName(userDto.getLastName());
        }
        if (userDto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        if (userDto.getShippingAddress() != null) {
            user.setShippingAddress(userDto.getShippingAddress());
        }
        if (userDto.getBillingAddress() != null) {
            user.setBillingAddress(userDto.getBillingAddress());
        }
        if (userDto.getPaymentMethod() != null) {
            user.setPaymentMethod(userDto.getPaymentMethod());
        }
        
        User updatedUser = userRepository.save(user);
        return convertToDto(updatedUser);
    }
    
    @Override
    public UserDto getUserById(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new UserNotFoundException(userId);
        }
        return convertToDto(user.get());
    }
    
    @Override
    public void deleteUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new UserNotFoundException(userId);
        }
        userRepository.deleteById(userId);
    }
    
    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setShippingAddress(user.getShippingAddress());
        dto.setBillingAddress(user.getBillingAddress());
        dto.setPaymentMethod(user.getPaymentMethod());
        // Don't set password in DTO for security
        return dto;
    }
    
    @Override
    public LoginResponse authenticateUser(LoginRequest loginRequest) {
        Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        
        if (userOptional.isEmpty()) {
            throw new InvalidCredentialsException();
        }
        
        User user = userOptional.get();
        
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        
        // Extract roles from authorities
        List<String> roles = user.getAuthorities().stream()
                .map(Authority::getAuthority)
                .collect(Collectors.toList());
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail(), roles);
        
        return new LoginResponse(user.getId(), token, user.getEmail(), user.getFirstName(), user.getLastName(), roles);
    }
    
    @Override
    public UserDto getUserByEmail(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found with email: " + email);
        }
        return convertToDto(user.get());
    }
    
    @Override
    public Long getUserIdByEmail(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found with email: " + email);
        }
        return user.get().getId();
    }
} 