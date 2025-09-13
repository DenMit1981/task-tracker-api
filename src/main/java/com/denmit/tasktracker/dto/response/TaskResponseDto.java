package com.denmit.tasktracker.dto.response;

import com.denmit.tasktracker.model.enums.Status;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TaskResponseDto(
        Long id,

        String title,

        String description,

        Status status,

        UserResponseDto creator,

        List<UserResponseDto> executors
) {
}
