package com.denmit.tasktracker.exception;

public class ExecutorNotFoundException extends RuntimeException {

    public ExecutorNotFoundException(String msg) {
        super(msg);
    }
}
