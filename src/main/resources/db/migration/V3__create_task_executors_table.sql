CREATE TABLE IF NOT EXISTS task_executors (
    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (task_id, user_id),
    CONSTRAINT fk_task_executor_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT fk_task_executor_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);