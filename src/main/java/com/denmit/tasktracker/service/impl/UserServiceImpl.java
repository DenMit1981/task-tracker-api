package com.denmit.tasktracker.service.impl;

import com.denmit.tasktracker.dto.request.UserLoginRequestDto;
import com.denmit.tasktracker.dto.request.UserRegisterRequestDto;
import com.denmit.tasktracker.dto.response.UserLoginResponseDto;
import com.denmit.tasktracker.dto.response.UserRegisterResponseDto;
import com.denmit.tasktracker.exception.AccessDeniedException;
import com.denmit.tasktracker.exception.PasswordMismatchException;
import com.denmit.tasktracker.exception.UserIsPresentException;
import com.denmit.tasktracker.exception.UserNotFoundException;
import com.denmit.tasktracker.mapper.UserMapper;
import com.denmit.tasktracker.model.User;
import com.denmit.tasktracker.model.enums.Role;
import com.denmit.tasktracker.repository.UserRepository;
import com.denmit.tasktracker.security.jwt.JwtTokenProvider;
import com.denmit.tasktracker.service.UserService;
import com.denmit.tasktracker.util.PasswordEncryptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private static final String USER_IS_PRESENT = "User with login %s is already present";
    private static final String USER_NOT_FOUND = "User with %s %s not found";
    private static final String USER_HAS_ANOTHER_PASSWORD = "User with login %s has another password. " +
            "Go to register or enter valid credentials";
    private static final String SUCCESSFUL_REGISTRATION = "User %s has been successfully registered";
    private static final String PASSWORDS_DO_NOT_MATCH = "Passwords don't match";
    private static final String CHANGE_ROLE_ACCESS_DENIED = "You can't change your own role or don't have access to change roles of others";

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncryptor passwordEncryptor;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public UserRegisterResponseDto registration(UserRegisterRequestDto userRegisterRequestDto) {
        validateUserBeforeSave(userRegisterRequestDto);

        String password = passwordEncryptor.encode(userRegisterRequestDto.getPassword());
        User user = userMapper.toUser(userRegisterRequestDto, password, Role.TASK_EXECUTOR);

        userRepository.save(user);

        log.info("New user : {}", user);

        return userMapper.toUserRegisterResponseDto(user, String.format(SUCCESSFUL_REGISTRATION, user.getName()));
    }

    @Override
    @Transactional
    public UserLoginResponseDto authentication(UserLoginRequestDto userLoginRequestDto) {
        User user = findByLoginAndPassword(userLoginRequestDto.getLogin(), userLoginRequestDto.getPassword());
        String token = jwtTokenProvider.createToken(user.getEmail(), user.getRole(), String.valueOf(user.getId()));

        return userMapper.toUserLoginResponseDto(user, token);
    }

    @Override
    @Transactional
    public void changeUserRole(String login, Long userId, Role newRole) {
        User currentUser = findByLogin(login);
        User roleChangeUser = findById(userId);

        if (currentUser.equals(roleChangeUser) || currentUser.getRole().equals(Role.TASK_EXECUTOR)) {
            throw new AccessDeniedException(CHANGE_ROLE_ACCESS_DENIED);
        }

        Role oldRole = roleChangeUser.getRole();

        roleChangeUser.setRole(newRole);
        userRepository.save(roleChangeUser);

        log.info("Role changed for user {} from {} to {}", roleChangeUser.getEmail(), oldRole, newRole);
    }

    private User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND, "id", userId)));
    }

    private User findByLoginAndPassword(String login, String password) {
        User user = findByLogin(login);

        if (!passwordEncryptor.matches(password, user.getPassword())) {
            throw new UserNotFoundException(String.format(USER_HAS_ANOTHER_PASSWORD, login));
        }

        return user;
    }

    private User findByLogin(String login) {
        return userRepository.findByEmail(login)
                .orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND, "login", login)));
    }

    private void validateUserBeforeSave(UserRegisterRequestDto userDto) {
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new UserIsPresentException(String.format(USER_IS_PRESENT, userDto.getEmail()));
        }
        if (!userDto.getPassword().equals(userDto.getConfirmPassword())) {
            throw new PasswordMismatchException(PASSWORDS_DO_NOT_MATCH);
        }
    }
}
