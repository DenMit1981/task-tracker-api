package com.denmit.tasktracker.dto.response;

import com.denmit.tasktracker.model.enums.Role;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserInfoResponseDto extends UserResponseDto {

    private String email;

    private Role role;
}
