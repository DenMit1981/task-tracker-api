package com.denmit.tasktracker.service.impl;

import com.denmit.tasktracker.dto.request.TaskRequestDto;
import com.denmit.tasktracker.dto.response.TaskResponseDto;
import com.denmit.tasktracker.exception.*;
import com.denmit.tasktracker.mapper.TaskMapper;
import com.denmit.tasktracker.model.Task;
import com.denmit.tasktracker.model.User;
import com.denmit.tasktracker.model.enums.Role;
import com.denmit.tasktracker.model.enums.Status;
import com.denmit.tasktracker.repository.TaskRepository;
import com.denmit.tasktracker.repository.UserRepository;
import com.denmit.tasktracker.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

    private static final String USER_NOT_FOUND = "User with %s %s not found";
    private static final String TASK_NOT_FOUND = "Task with %s %s not found";

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Override
    @Transactional
    @CacheEvict(value = {"tasks", "tasks_all", "tasks_my"}, allEntries = true)
    public TaskResponseDto createTask(TaskRequestDto taskRequestDto, String login) {
        checkAccess(login);

        User creator = getUserByLogin(login);

        Task task = taskMapper.toEntity(taskRequestDto);
        task.setCreator(creator);
        task.setStatus(Status.NEW);

        List<User> executors = validateAndGetExecutors(taskRequestDto.getExecutorIds(), creator);
        executors.forEach(task::addExecutor);

        taskRepository.save(task);

        log.info("New task " + task.getTitle() + " has been created by user: " + login);

        return taskMapper.toResponseDto(task);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"tasks", "tasks_all", "tasks_my"}, allEntries = true)
    public TaskResponseDto updateTask(Long taskId, TaskRequestDto taskRequestDto, String login) {
        checkAccess(login);

        User currentUser = getUserByLogin(login);
        Task task = getTaskById(taskId);

        checkCreator(task, currentUser);

        task.setTitle(taskRequestDto.getTitle());
        task.setDescription(taskRequestDto.getDescription());

        List<User> executors = validateAndGetExecutors(taskRequestDto.getExecutorIds(), currentUser);
        task.setExecutors(executors);

        taskRepository.save(task);

        log.info("Task " + task.getTitle() + " has been updated by user: " + login);

        return taskMapper.toResponseDto(task);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"tasks", "tasks_all", "tasks_my"}, allEntries = true)
    public void deleteById(Long taskId, String login) {
        checkAccess(login);

        User currentUser = getUserByLogin(login);
        Task task = getTaskById(taskId);

        checkCreator(task, currentUser);

        taskRepository.delete(task);

        log.info("Task with id {} deleted by creator {}", taskId, login);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "tasks_all", key = "#page + '-' + #size + '-' + #sortBy + '-' + #direction")
    public List<TaskResponseDto> getAllTasks(int page, int size, String sortBy, Sort.Direction direction) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        return taskRepository.findAll(pageable)
                .map(taskMapper::toResponseDto)
                .getContent();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "tasks_my", key = "#login + '-' + #page + '-' + #size + '-' + #sortBy + '-' + #direction")
    public List<TaskResponseDto> getMyTasks(String login, int page, int size, String sortBy, Sort.Direction direction) {
        User currentUser = getUserByLogin(login);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        return taskRepository.findDistinctByCreatorOrExecutorsContaining(currentUser, currentUser, pageable)
                .map(taskMapper::toResponseDto)
                .getContent();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "tasks", key = "#taskId")
    public TaskResponseDto getById(Long taskId) {
        return taskMapper.toResponseDto(getTaskById(taskId));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"tasks", "tasks_all", "tasks_my"}, allEntries = true)
    public TaskResponseDto changeTaskStatus(Long taskId, Status newStatus, String login) {
        checkAccess(login);

        User currentUser = getUserByLogin(login);
        Task task = getTaskById(taskId);

        checkCreator(task, currentUser);

        Status oldStatus = task.getStatus();

        validateStatusTransition(oldStatus, newStatus);

        task.setStatus(newStatus);

        Task savedTask = taskRepository.save(task);

        log.info("User {} (id={}) changed status of Task {} (id={}) from {} to {}",
                currentUser.getEmail(), currentUser.getId(), savedTask.getTitle(), savedTask.getId(), oldStatus, newStatus
        );

        return taskMapper.toResponseDto(savedTask);
    }

    private Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(String.format(TASK_NOT_FOUND, "id", taskId)));
    }

    private User getUserByLogin(String login) {
        return userRepository.findByEmail(login)
                .orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND, "login", login)));
    }

    private void checkCreator(Task task, User currentUser) {
        if (!task.getCreator().equals(currentUser)) {
            throw new AccessDeniedException("Only the creator of the task can modify it");
        }
    }

    private void checkAccess(String login) {
        User currentUser = getUserByLogin(login);
        Role actualRole = currentUser.getRole();

        if (!actualRole.equals(Role.TASK_CREATOR)) {
            throw new AccessDeniedException("Access denied for role: " + actualRole);
        }
    }

    private void validateStatusTransition(Status currentStatus, Status newStatus) {
        if (currentStatus != null && !currentStatus.canTransitionTo(newStatus)) {
            throw new ChangeStatusException("Cannot change task status from " + currentStatus + " to " + newStatus);
        }
    }

    private List<User> validateAndGetExecutors(List<Long> executorIds, User creator) {
        if (executorIds == null || executorIds.isEmpty()) {
            return Collections.emptyList();
        }

        if (executorIds.contains(creator.getId())) {
            throw new AccessDeniedException("Creator cannot be assigned as executor");
        }

        List<User> executors = userRepository.findAllByIdIn(executorIds);

        if (executors.size() != executorIds.size()) {
            throw new ExecutorNotFoundException("One or more executor IDs are invalid");
        }

        return executors;
    }
}
