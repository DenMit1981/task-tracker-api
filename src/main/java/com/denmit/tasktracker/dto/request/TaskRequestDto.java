package com.denmit.tasktracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TaskRequestDto {

    private static final String TITLE_REQUIRED = "Title must not be blank";
    private static final String DESCRIPTION_REQUIRED = "Description must not be blank";
    private static final String TITLE_TOO_LONG = "Title must not exceed 255 characters";
    private static final String DESCRIPTION_TOO_LONG = "Description must not exceed 2000 characters";
    private static final String AT_LEAST_ONE_EXECUTOR = "At least one executor is required";

    @NotBlank(message = TITLE_REQUIRED)
    @Size(max = 255, message = TITLE_TOO_LONG)
    private String title;

    @NotBlank(message = DESCRIPTION_REQUIRED)
    @Size(max = 2000, message = DESCRIPTION_TOO_LONG)
    private String description;

    @NotEmpty(message = AT_LEAST_ONE_EXECUTOR)
    @Size(min = 1, message = AT_LEAST_ONE_EXECUTOR)
    private List<Long> executorIds;
}
