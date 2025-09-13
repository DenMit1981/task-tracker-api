package com.denmit.tasktracker.controller;

import com.denmit.tasktracker.dto.request.UserLoginRequestDto;
import com.denmit.tasktracker.dto.request.UserRegisterRequestDto;
import com.denmit.tasktracker.dto.response.UserLoginResponseDto;
import com.denmit.tasktracker.dto.response.UserRegisterResponseDto;
import com.denmit.tasktracker.model.enums.Role;
import com.denmit.tasktracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@Tag(name = "User controller")
public class UserController {

    private final UserService userService;

    @PostMapping("/signup")
    @Operation(summary = "Registration a new user")
    @ResponseStatus(HttpStatus.CREATED)
    public UserRegisterResponseDto registration(@RequestBody @Valid UserRegisterRequestDto userDto) {
        return userService.registration(userDto);
    }

    @PostMapping("/signin")
    @Operation(summary = "Authentication and generation JWT token")
    @ResponseStatus(HttpStatus.OK)
    public UserLoginResponseDto authentication(@RequestBody @Valid UserLoginRequestDto userDto) {
        return userService.authentication(userDto);
    }

    @PutMapping("/{userId}/change-role")
    @Operation(summary = "Creator: Change user role")
    @ResponseStatus(HttpStatus.OK)
    public void changeRole(Principal principal, @PathVariable Long userId, @RequestParam Role newRole) {
        userService.changeUserRole(principal.getName(), userId, newRole);
    }
}
