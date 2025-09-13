package com.denmit.tasktracker.service;

import com.denmit.tasktracker.dto.request.UserLoginRequestDto;
import com.denmit.tasktracker.dto.request.UserRegisterRequestDto;
import com.denmit.tasktracker.dto.response.UserLoginResponseDto;
import com.denmit.tasktracker.dto.response.UserRegisterResponseDto;
import com.denmit.tasktracker.model.enums.Role;

public interface UserService {

    UserRegisterResponseDto registration(UserRegisterRequestDto userRegisterRequestDto);

    UserLoginResponseDto authentication(UserLoginRequestDto userDto);

    void changeUserRole(String login, Long userId, Role newRole);
}
