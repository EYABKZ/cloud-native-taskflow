
package com.TaskFlow.user_service.controller;

import com.TaskFlow.user_service.dto.UserRequest;
import com.TaskFlow.user_service.dto.UserResponse;
import com.TaskFlow.user_service.entity.UserStatus;
import com.TaskFlow.user_service.exception.GlobalExceptionHandler;
import com.TaskFlow.user_service.exception.UserNotFoundException;
import com.TaskFlow.user_service.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private UserResponse createResponse() {
        return new UserResponse(
                1L,
                "Ahmed",
                "Ben Ali",
                "ahmed@example.com",
                UserStatus.ACTIVE,
                LocalDateTime.of(2026, 11, 25, 10, 0)
        );
    }

    @Test
    void shouldCreateUser() throws Exception {

        when(userService.createUser(any(UserRequest.class)))
                .thenReturn(createResponse());

        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("""
                                {
                                    "firstName": "Ahmed",
                                    "lastName": "Ben Ali",
                                    "email": "ahmed@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Ahmed"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldRejectInvalidUserRequest() throws Exception {

        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("""
                                {
                                    "firstName": "",
                                    "lastName": "Ben Ali",
                                    "email": "invalid-email"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldGetAllUsers() throws Exception {

        when(userService.getAllUsers())
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Ahmed"));
    }

    @Test
    void shouldGetUserById() throws Exception {

        when(userService.getUserById(1L))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ahmed@example.com"));
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() throws Exception {

        when(userService.getUserById(99L))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void shouldUpdateUser() throws Exception {

        when(userService.updateUser(eq(1L), any(UserRequest.class)))
                .thenReturn(createResponse());

        mockMvc.perform(put("/api/users/1")
                        .contentType("application/json")
                        .content("""
                                {
                                    "firstName": "Ahmed",
                                    "lastName": "Ben Ali",
                                    "email": "ahmed@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldUpdateUserStatus() throws Exception {

        UserResponse inactiveResponse = new UserResponse(
                1L,
                "Ahmed",
                "Ben Ali",
                "ahmed@example.com",
                UserStatus.INACTIVE,
                LocalDateTime.of(2026, 11, 25, 10, 0)
        );

        when(userService.updateUserStatus(1L, UserStatus.INACTIVE))
                .thenReturn(inactiveResponse);

        mockMvc.perform(patch("/api/users/1/status")
                        .contentType("application/json")
                        .content("""
                                {
                                    "status": "INACTIVE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void shouldDeleteUser() throws Exception {

        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }
}
