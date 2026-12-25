package com.youthconnect.youthconnect_id.task.service;

import java.util.List;

import com.youthconnect.youthconnect_id.task.dto.TaskEditRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskHyperlinkRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskResponse;
import com.youthconnect.youthconnect_id.task.enums.TaskStatus;

public interface TaskService {
    TaskResponse createTask(TaskRequest request, int skOfficialId);
    TaskResponse editTask(int taskId, TaskEditRequest request);
    void deleteTask(int taskId);
    List<TaskResponse> getAllTasks();
    TaskResponse updateTaskStatus(int taskId, TaskStatus status);
    TaskResponse addHyperlink(int taskId, TaskHyperlinkRequest request);
}