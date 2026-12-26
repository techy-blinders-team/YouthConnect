package com.youthconnect.youthconnect_id.task.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.youthconnect.youthconnect_id.skofficial.model.SkOfficialsUser;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.support.ServiceTestSupport;
import com.youthconnect.youthconnect_id.task.dto.TaskEditRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskResponse;
import com.youthconnect.youthconnect_id.task.enums.TaskStatus;
import com.youthconnect.youthconnect_id.task.service.TaskService;

class TaskServiceImplTests extends ServiceTestSupport {

    @Autowired
    private TaskService taskService;

    @Autowired
    private SkOfficialRepo skOfficialRepo;

    @Test
    void emailsTheOfficialInChargeOfANewTask() {
        SkOfficialsUser official = new SkOfficialsUser();
        official.setFirstName("Ben");
        official.setLastName("Reyes");
        official.setEmail("ben@test.local");
        int officialId = skOfficialRepo.saveAndFlush(official).getAdminId();

        TaskResponse task = taskService.createTask(request("ben reyes"), officialId);

        assertThat(task.getStatus()).isEqualTo("PRIO");
        assertThat(task.getAdminId()).isEqualTo(officialId);
        verify(emailService).sendTaskAssignmentNotificationAsync(eq("ben@test.local"), eq("Ben Reyes"),
                eq("HOST EMCEE"), any(), eq("No due date set"), eq("Ben Reyes"));
    }

    @Test
    void createsATaskForSomeoneWithoutAnAccount() {
        taskService.createTask(request("Nobody Known"), 1);

        assertThat(taskService.getAllTasks()).hasSize(1);
        verifyNoInteractions(emailService);
    }

    @Test
    void keepsTheStatusWhenAnEditLeavesItOut() {
        int taskId = taskService.createTask(request(null), 1).getTaskId();
        taskService.updateTaskStatus(taskId, TaskStatus.DONE);

        TaskEditRequest edit = new TaskEditRequest();
        edit.setTasking("LOGISTICS");

        TaskResponse edited = taskService.editTask(taskId, edit);
        assertThat(edited.getTasking()).isEqualTo("LOGISTICS");
        assertThat(edited.getStatus()).isEqualTo("DONE");
    }

    private TaskRequest request(String skIncharge) {
        TaskRequest request = new TaskRequest();
        request.setTasking("HOST_EMCEE");
        request.setSkIncharge(skIncharge);
        return request;
    }
}
