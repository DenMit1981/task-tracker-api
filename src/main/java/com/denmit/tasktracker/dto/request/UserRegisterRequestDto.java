package com.denmit.tasktracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegisterRequestDto {

    private static final String NAME = "Enter name";
    private static final String PASSWORD = "Enter password";
    private static final String CONFIRM_PASSWORD = "Confirm password";
    private static final String EMAIL = "Enter email";
    private static final String WRONG_SIZE_OF_NAME_OR_PASSWORD = "Name or password shouldn't be less than 4 symbols";
    private static final String WRONG_SIZE_OF_REG_NUMBER = "Registration number shouldn't be less than 8 symbols";
    private static final String INVALID_LOGIN_OR_PASSWORD = "Login or password should contains Latin letters";
    private static final String INVALID_NUMBER_OF_SYMBOLS_FOR_EMAIL = "Email shouldn't be less than 6 symbols";
    private static final String INVALID_EMAIL = "Email should contain symbol @";

    @NotBlank(message = NAME)
    @Size(min = 4, message = WRONG_SIZE_OF_NAME_OR_PASSWORD)
    private String name;

    @NotBlank(message = PASSWORD)
    @Size(min = 4, message = WRONG_SIZE_OF_NAME_OR_PASSWORD)
    private String password;

    @NotBlank(message = CONFIRM_PASSWORD)
    @Size(min = 4, message = WRONG_SIZE_OF_NAME_OR_PASSWORD)
    private String confirmPassword;

    @NotBlank(message = EMAIL)
    @Size(min = 6, message = INVALID_NUMBER_OF_SYMBOLS_FOR_EMAIL)
    @Email(regexp = "^[^@|\\.].+@.+\\..+[^@|\\.]$", message = INVALID_EMAIL)
    private String email;
}
