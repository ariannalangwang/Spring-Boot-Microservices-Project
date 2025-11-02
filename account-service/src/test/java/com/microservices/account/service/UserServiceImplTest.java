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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserServiceImpl userService;

    private UserDto userDto;
    private User user;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        userDto = new UserDto();
        userDto.setEmail("test@example.com");
        userDto.setFirstName("John");
        userDto.setLastName("Doe");
        userDto.setPassword("password123");
        userDto.setShippingAddress("123 Main St");
        userDto.setBillingAddress("123 Main St");
        userDto.setPaymentMethod("Credit Card");

        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("encodedPassword");
        user.setShippingAddress("123 Main St");
        user.setBillingAddress("123 Main St");
        user.setPaymentMethod("Credit Card");
        user.setAuthorities(Arrays.asList(new Authority("ROLE_USER")));

        loginRequest = new LoginRequest("test@example.com", "password123");
    }

    @Test
    void createUser_Success() {
        // Given
        when(userRepository.existsByEmail(userDto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(userDto.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        UserDto result = userService.createUser(userDto);

        // Then
        assertNotNull(result);
        assertEquals(userDto.getEmail(), result.getEmail());
        assertEquals(userDto.getFirstName(), result.getFirstName());
        assertEquals(userDto.getLastName(), result.getLastName());
        assertEquals(userDto.getShippingAddress(), result.getShippingAddress());
        assertEquals(userDto.getBillingAddress(), result.getBillingAddress());
        assertEquals(userDto.getPaymentMethod(), result.getPaymentMethod());
        assertEquals(1L, result.getId());
        
        verify(userRepository).existsByEmail(userDto.getEmail());
        verify(passwordEncoder).encode(userDto.getPassword());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_UserAlreadyExists() {
        // Given
        when(userRepository.existsByEmail(userDto.getEmail())).thenReturn(true);

        // When & Then
        UserAlreadyExistsException exception = assertThrows(
            UserAlreadyExistsException.class,
            () -> userService.createUser(userDto)
        );

        assertEquals("User with email test@example.com already exists", exception.getMessage());
        verify(userRepository).existsByEmail(userDto.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_Success() {
        // Given
        Long userId = 1L;
        UserDto updateDto = new UserDto();
        updateDto.setFirstName("Jane");
        updateDto.setLastName("Smith");
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        UserDto result = userService.updateUser(userId, updateDto);

        // Then
        assertNotNull(result);
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUser_UserNotFound() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class,
            () -> userService.updateUser(userId, userDto)
        );

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_WithPassword() {
        // Given
        Long userId = 1L;
        UserDto updateDto = new UserDto();
        updateDto.setPassword("newPassword");
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        userService.updateUser(userId, updateDto);

        // Then
        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getUserById_Success() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // When
        UserDto result = userService.getUserById(userId);

        // Then
        assertNotNull(result);
        assertEquals(user.getId(), result.getId());
        assertEquals(user.getEmail(), result.getEmail());
        assertEquals(user.getFirstName(), result.getFirstName());
        assertEquals(user.getLastName(), result.getLastName());
        assertEquals(user.getShippingAddress(), result.getShippingAddress());
        assertEquals(user.getBillingAddress(), result.getBillingAddress());
        assertEquals(user.getPaymentMethod(), result.getPaymentMethod());
        
        verify(userRepository).findById(userId);
    }

    @Test
    void getUserById_UserNotFound() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class,
            () -> userService.getUserById(userId)
        );

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository).findById(userId);
    }

    @Test
    void deleteUser_Success() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // When
        userService.deleteUser(userId);

        // Then
        verify(userRepository).findById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void deleteUser_UserNotFound() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class,
            () -> userService.deleteUser(userId)
        );

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository).findById(userId);
        verify(userRepository, never()).deleteById(userId);
    }

    @Test
    void authenticateUser_Success() {
        // Given
        String token = "jwt-token";
        List<String> roles = Arrays.asList("ROLE_USER");
        
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(user.getEmail(), roles)).thenReturn(token);

        // When
        LoginResponse result = userService.authenticateUser(loginRequest);

        // Then
        assertNotNull(result);
        assertEquals(user.getId(), result.getUserId());
        assertEquals(token, result.getToken());
        assertEquals(user.getEmail(), result.getEmail());
        assertEquals(user.getFirstName(), result.getFirstName());
        assertEquals(user.getLastName(), result.getLastName());
        assertEquals(roles, result.getRoles());
        
        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder).matches(loginRequest.getPassword(), user.getPassword());
        verify(jwtUtil).generateToken(user.getEmail(), roles);
    }

    @Test
    void authenticateUser_UserNotFound() {
        // Given
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.empty());

        // When & Then
        InvalidCredentialsException exception = assertThrows(
            InvalidCredentialsException.class,
            () -> userService.authenticateUser(loginRequest)
        );

        assertEquals("Invalid email or password", exception.getMessage());
        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyList());
    }

    @Test
    void authenticateUser_InvalidPassword() {
        // Given
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())).thenReturn(false);

        // When & Then
        InvalidCredentialsException exception = assertThrows(
            InvalidCredentialsException.class,
            () -> userService.authenticateUser(loginRequest)
        );

        assertEquals("Invalid email or password", exception.getMessage());
        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder).matches(loginRequest.getPassword(), user.getPassword());
        verify(jwtUtil, never()).generateToken(anyString(), anyList());
    }
}