package com.denmit.tasktracker.repository;

import com.denmit.tasktracker.model.Task;
import com.denmit.tasktracker.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findDistinctByCreatorOrExecutorsContaining(User creator, User executor, Pageable pageable);
}
