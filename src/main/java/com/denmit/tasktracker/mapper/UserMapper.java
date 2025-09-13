package com.denmit.tasktracker.mapper;

import com.denmit.tasktracker.dto.request.UserRegisterRequestDto;
import com.denmit.tasktracker.dto.response.UserInfoResponseDto;
import com.denmit.tasktracker.dto.response.UserLoginResponseDto;
import com.denmit.tasktracker.dto.response.UserRegisterResponseDto;
import com.denmit.tasktracker.model.User;
import com.denmit.tasktracker.model.enums.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "password", expression = "java(password)")
    User toUser(UserRegisterRequestDto userRegisterRequestDto, String password, Role role);

    UserRegisterResponseDto toUserRegisterResponseDto(User user, String message);

    UserLoginResponseDto toUserLoginResponseDto(User user, String token);

    UserInfoResponseDto toUserResponseDto(User user);
}
