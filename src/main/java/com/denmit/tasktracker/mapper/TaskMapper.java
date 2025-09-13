package com.denmit.tasktracker.mapper;

import com.denmit.tasktracker.dto.request.TaskRequestDto;
import com.denmit.tasktracker.dto.response.TaskResponseDto;
import com.denmit.tasktracker.dto.response.UserResponseDto;
import com.denmit.tasktracker.model.Task;
import com.denmit.tasktracker.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaskMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "executors", ignore = true)
    Task toEntity(TaskRequestDto dto);

    @Mapping(target = "creator", expression = "java(toUserResponseDto(task.getCreator()))")
    @Mapping(target = "executors", expression = "java(toUserResponseDtoList(task.getExecutors()))")
    TaskResponseDto toResponseDto(Task task);

    UserResponseDto toUserResponseDto(User user);

    default List<UserResponseDto> toUserResponseDtoList(List<User> users) {
        return users == null ? List.of()
                : users.stream()
                .map(this::toUserResponseDto)
                .toList();
    }
}
