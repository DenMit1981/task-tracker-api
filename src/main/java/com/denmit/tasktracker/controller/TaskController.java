package com.denmit.tasktracker.controller;

import com.denmit.tasktracker.dto.request.TaskRequestDto;
import com.denmit.tasktracker.dto.response.TaskResponseDto;
import com.denmit.tasktracker.model.enums.Status;
import com.denmit.tasktracker.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/tasks")
@Tag(name = "Task controller")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Creator: Create new task")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDto create(@Valid @RequestBody TaskRequestDto request, Principal principal) {
        return taskService.createTask(request, principal.getName());
    }

    @PutMapping("/{taskId}")
    @Operation(summary = "Creator: Update own task")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponseDto updateTask(Principal principal, @PathVariable Long taskId,
                                      @Valid @RequestBody TaskRequestDto taskRequestDto) {
        return taskService.updateTask(taskId, taskRequestDto, principal.getName());
    }

    @DeleteMapping("{taskId}")
    @Operation(summary = "Creator: Delete own task")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long taskId, Principal principal) {
        taskService.deleteById(taskId, principal.getName());
    }

    @GetMapping
    @Operation(summary = "Get all tasks (with sorting and paging)")
    @ResponseStatus(HttpStatus.OK)
    public List<TaskResponseDto> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction) {
        return taskService.getAllTasks(page, size, sortBy, direction);
    }

    @GetMapping("/my")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get tasks of current user (with sorting and paging)")
    public List<TaskResponseDto> getMyTasks(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction) {

        return taskService.getMyTasks(principal.getName(), page, size, sortBy, direction);
    }

    @GetMapping("/{taskId}")
    @Operation(summary = "Get task by id")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponseDto getTaskById(@PathVariable Long taskId) {
        return taskService.getById(taskId);
    }

    @PatchMapping("/{taskId}/change-status")
    @Operation(summary = "Creator: Change task status")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponseDto changeStatus(@PathVariable Long taskId, @RequestParam Status status, Principal principal) {
        return taskService.changeTaskStatus(taskId, status, principal.getName());
    }
}
