import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Tasking, TaskStatus } from '@core/models/enums';
import { TaskEditRequest, TaskResponse } from '@core/models/task.model';
import { SkOfficialManagementService } from '@core/services/sk-official-management.service';
import { Pagination } from '@shared/pagination/pagination';
import { pageItems } from '@shared/pagination/paging';
import { PageToasts } from '@shared/toast-stack/page-toasts';
import { ToastStack } from '@shared/toast-stack/toast-stack';
import { matchesSearch } from '@shared/utils/search';
import { SkOfficialProfileService } from '../services/sk-official-profile.service';
import { TaskTrackerService } from '../services/task-tracker.service';
import { TaskDetailsModal } from './task-details-modal/task-details-modal';
import {
  compareTasks,
  formatDueDate,
  isKnownStatus,
  statusClass,
  statusLabel,
  taskingLabel,
} from './task-display';
import { TaskFormModal } from './task-form-modal/task-form-modal';

type TaskTab = 'all' | 'assigned';

/** The tasks of the SK officials. */
@Component({
  selector: 'app-task-tracker',
  imports: [CommonModule, FormsModule, Pagination, ToastStack, TaskDetailsModal, TaskFormModal],
  providers: [PageToasts],
  templateUrl: './task-tracker.html',
  styleUrl: './task-tracker.scss',
})
export class TaskTracker implements OnInit {
  private readonly taskService = inject(TaskTrackerService);
  private readonly officialService = inject(SkOfficialManagementService);
  private readonly profileService = inject(SkOfficialProfileService);
  private readonly toasts = inject(PageToasts);

  protected readonly TaskStatus = TaskStatus;
  protected readonly taskings = Object.values(Tasking);
  protected readonly statusFilters = [
    { value: 'ALL', label: 'All Statuses' },
    { value: 'PRIO', label: 'PRIO' },
    { value: 'TODO', label: 'TO DO' },
    { value: 'IN_PROGRESS', label: 'IN PROGRESS' },
    { value: 'DONE', label: 'DONE' },
    { value: 'CUSTOM', label: 'CUSTOM' },
  ];

  protected readonly pageSize = 15;
  protected readonly page = signal(1);
  protected readonly tab = signal<TaskTab>('all');
  protected readonly search = signal('');
  protected readonly taskingFilter = signal('ALL');
  protected readonly inchargeFilter = signal('ALL');
  protected readonly statusFilter = signal('ALL');
  protected readonly tasks = signal<TaskResponse[]>([]);
  protected readonly officialNames = signal<string[]>([]);
  protected readonly viewedTask = signal<TaskResponse | null>(null);
  protected readonly deletingTask = signal<TaskResponse | null>(null);
  /** What the form is open for: a task to change, "new", or nothing. */
  protected readonly formTarget = signal<TaskResponse | 'new' | null>(null);
  protected isLoading = false;
  protected isDeleting = false;
  protected errorMessage = '';

  private readonly me = signal({ adminId: 0, name: 'SK Official' });

  protected readonly shownTasks = computed(() =>
    this.tasks()
      .filter(
        (task) =>
          (this.tab() === 'all' ||
            task.adminId === this.me().adminId ||
            task.skIncharge === this.me().name) &&
          (this.taskingFilter() === 'ALL' || task.tasking === this.taskingFilter()) &&
          (this.inchargeFilter() === 'ALL' || task.skIncharge === this.inchargeFilter()) &&
          this.matchesStatus(task) &&
          matchesSearch(this.search(), [task.taskDescription, task.tasking, task.skIncharge]),
      )
      .sort(compareTasks),
  );
  protected readonly pageTasks = computed(() =>
    pageItems(this.shownTasks(), this.page(), this.pageSize),
  );
  protected readonly isFiltered = computed(
    () =>
      !!this.search() ||
      [this.taskingFilter(), this.inchargeFilter(), this.statusFilter()].some(
        (value) => value !== 'ALL',
      ),
  );

  protected readonly formatDueDate = formatDueDate;
  protected readonly isKnownStatus = isKnownStatus;
  protected readonly statusClass = statusClass;
  protected readonly statusLabel = statusLabel;
  protected readonly taskingLabel = taskingLabel;

  ngOnInit(): void {
    // The dashboard can open this page on a tab, with a task to show
    const { activeTab, openTaskId } = history.state ?? {};
    this.tab.set(activeTab || 'all');

    this.profileService.getProfile().subscribe((profile) => this.me.set(profile));
    this.officialService.getSkOfficials().subscribe({
      next: (officials) =>
        this.officialNames.set(
          officials.map((official) => `${official.firstName} ${official.lastName}`.trim()),
        ),
      error: (error) => console.error('Error loading SK officials:', error),
    });
    this.loadTasks(openTaskId);
  }

  protected switchTab(tab: TaskTab): void {
    this.tab.set(tab);
    this.taskingFilter.set('ALL');
    this.inchargeFilter.set('ALL');
    this.statusFilter.set('ALL');
    this.page.set(1);
  }

  protected inchargeOf(task: TaskResponse): string {
    const me = this.me();
    return (
      task.skIncharge || (task.adminId === me.adminId ? me.name : `SK Official #${task.adminId}`)
    );
  }

  protected createTask(request: TaskEditRequest): void {
    this.isLoading = true;
    this.toasts.show('Creating task...');

    this.taskService.createTask({ ...request, adminId: this.me().adminId }).subscribe({
      next: (task) => {
        this.tasks.update((tasks) => [task, ...tasks]);
        this.isLoading = false;
        this.toasts.show('Task created successfully! Email notification sent.');
      },
      error: (error) => {
        console.error('Error creating task:', error);
        this.isLoading = false;
        this.toasts.error('Failed to create task');
      },
    });
  }

  protected setStatus(task: TaskResponse, status: TaskStatus): void {
    this.taskService.updateTaskStatus(task.taskId, status).subscribe({
      next: (updated) => {
        this.replaceTask(updated);
        this.toasts.show(`Task status updated to ${status}`);
      },
      error: (error) => {
        console.error('Error updating status:', error);
        this.errorMessage = 'Failed to update task status';
      },
    });
  }

  protected replaceTask(changed: TaskResponse): void {
    this.tasks.update((tasks) =>
      tasks.map((task) => (task.taskId === changed.taskId ? changed : task)),
    );
    this.viewedTask.update((task) => (task?.taskId === changed.taskId ? changed : task));
  }

  protected deleteTask({ taskId }: TaskResponse): void {
    this.isDeleting = true;
    this.taskService.deleteTask(taskId).subscribe({
      next: () => {
        this.tasks.update((tasks) => tasks.filter((task) => task.taskId !== taskId));
        this.isDeleting = false;
        this.deletingTask.set(null);
        this.toasts.show('Task deleted successfully!');
      },
      error: (error) => {
        console.error('Error deleting task:', error);
        this.errorMessage = 'Failed to delete task';
        this.isDeleting = false;
      },
    });
  }

  private loadTasks(openTaskId?: number): void {
    this.isLoading = true;
    this.taskService.getAllTasks().subscribe({
      next: (tasks) => {
        this.tasks.set(tasks);
        this.isLoading = false;
        this.viewedTask.set(tasks.find((task) => task.taskId === openTaskId) ?? null);
      },
      error: (error) => {
        console.error('Error loading tasks:', error);
        this.errorMessage = 'Failed to load tasks';
        this.isLoading = false;
      },
    });
  }

  private matchesStatus(task: TaskResponse): boolean {
    const filter = this.statusFilter();
    return (
      filter === 'ALL' ||
      task.status === filter ||
      (filter === 'CUSTOM' && !isKnownStatus(task.status))
    );
  }
}
