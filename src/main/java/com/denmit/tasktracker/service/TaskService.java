package com.denmit.tasktracker.service;

import com.denmit.tasktracker.dto.request.TaskRequestDto;
import com.denmit.tasktracker.dto.response.TaskResponseDto;
import com.denmit.tasktracker.model.enums.Status;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface TaskService {

    TaskResponseDto createTask(TaskRequestDto dto, String login);

    TaskResponseDto updateTask(Long taskId, TaskRequestDto taskRequestDto, String login);

    void deleteById(Long taskId, String login);

    List<TaskResponseDto> getAllTasks(int page, int size, String sortBy, Sort.Direction direction);

    List<TaskResponseDto> getMyTasks(String login, int page, int size, String sortBy, Sort.Direction direction);

    TaskResponseDto getById(Long taskId);

    TaskResponseDto changeTaskStatus(Long taskId, Status newStatus, String login);
}
