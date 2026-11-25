
package com.TaskFlow.user_service.service;

import com.TaskFlow.user_service.dto.UserRequest;
import com.TaskFlow.user_service.dto.UserResponse;
import com.TaskFlow.user_service.entity.User;
import com.TaskFlow.user_service.entity.UserStatus;
import com.TaskFlow.user_service.exception.EmailAlreadyExistsException;
import com.TaskFlow.user_service.exception.UserNotFoundException;
import com.TaskFlow.user_service.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFirstName("Ahmed");
        user.setLastName("Ben Ali");
        user.setEmail("ahmed@example.com");
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void shouldCreateUser() {

        UserRequest request = new UserRequest(
                "Ahmed",
                "Ben Ali",
                "ahmed@example.com"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User savedUser = invocation.getArgument(0);
                    savedUser.setId(1L);
                    savedUser.setCreatedAt(LocalDateTime.now());
                    return savedUser;
                });

        UserResponse response = userService.createUser(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Ahmed", response.firstName());
        assertEquals("Ben Ali", response.lastName());
        assertEquals("ahmed@example.com", response.email());
        assertEquals(UserStatus.ACTIVE, response.status());

        verify(userRepository).existsByEmail(request.email());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        UserRequest request = new UserRequest(
                "Ahmed",
                "Ben Ali",
                "ahmed@example.com"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldGetUserById() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertEquals(1L, response.id());
        assertEquals("Ahmed", response.firstName());
        assertEquals(UserStatus.ACTIVE, response.status());

        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(99L)
        );
    }

@Test
void shouldUpdateUser() {

    UserRequest request = new UserRequest(
            "Ahmed",
            "Ben Salah",
            "ahmed.new@example.com"
    );

    when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));

    when(userRepository.existsByEmailAndIdNot(
            request.email(), 1L))
            .thenReturn(false);

    when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    UserResponse response = userService.updateUser(1L, request);

    assertEquals("Ahmed", response.firstName());
    assertEquals("Ben Salah", response.lastName());
    assertEquals("ahmed.new@example.com", response.email());

    verify(userRepository).save(user);
}

@Test
void shouldThrowExceptionWhenUpdatingWithExistingEmail() {

    UserRequest request = new UserRequest(
            "Ahmed",
            "Ben Salah",
            "existing@example.com"
    );

    when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));

    when(userRepository.existsByEmailAndIdNot(
            request.email(), 1L))
            .thenReturn(true);

    assertThrows(
            EmailAlreadyExistsException.class,
            () -> userService.updateUser(1L, request)
    );

    verify(userRepository, never()).save(any(User.class));
}

@Test
void shouldUpdateUserStatus() {

    when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));

    when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    UserResponse response =
            userService.updateUserStatus(1L, UserStatus.INACTIVE);

    assertEquals(UserStatus.INACTIVE, response.status());

    verify(userRepository).save(user);
}

@Test
void shouldDeleteUser() {

    when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));

    userService.deleteUser(1L);

    verify(userRepository).delete(user);
}

@Test
void shouldThrowExceptionWhenDeletingNonExistingUser() {

    when(userRepository.findById(99L))
            .thenReturn(Optional.empty());

    assertThrows(
            UserNotFoundException.class,
            () -> userService.deleteUser(99L)
    );

    verify(userRepository, never()).delete(any(User.class));
}

}
