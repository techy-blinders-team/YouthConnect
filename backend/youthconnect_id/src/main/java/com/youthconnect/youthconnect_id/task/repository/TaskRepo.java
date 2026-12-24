package com.youthconnect.youthconnect_id.task.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.youthconnect.youthconnect_id.task.model.Task;

@Repository
public interface TaskRepo extends JpaRepository<Task, Integer> {
    List<Task> findByAdminId(int adminId);
}