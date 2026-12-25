import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Tasking, TaskStatus } from '@core/models/enums';
import { TaskEditRequest, TaskResponse } from '@core/models/task.model';
import { ScrollShadows } from '@shared/scroll-shadows/scroll-shadows';
import { PageToasts } from '@shared/toast-stack/page-toasts';
import { toDateTimeInput } from '@shared/utils/dates';
import { TaskTrackerService } from '../../services/task-tracker.service';
import { isKnownStatus, taskingLabel } from '../task-display';

/** The choice that lets the user type a value of their own. */
const CUSTOM = 'CUSTOM';

/** The form for a new task, or for changes to the given task with a question before saving. */
@Component({
  selector: 'app-task-form-modal',
  imports: [CommonModule, ReactiveFormsModule, ScrollShadows],
  templateUrl: './task-form-modal.html',
  styleUrl: './task-form-modal.scss',
})
export class TaskFormModal implements OnInit {
  private readonly taskService = inject(TaskTrackerService);
  private readonly toasts = inject(PageToasts);

  /** The task to change, or null to make a new one. */
  readonly task = input<TaskResponse | null>(null);
  readonly officialNames = input.required<string[]>();
  /** A new task for the page to create. */
  readonly create = output<TaskEditRequest>();
  /** The changed task as it was saved. */
  readonly saved = output<TaskResponse>();
  readonly closed = output<void>();

  protected readonly taskings = Object.values(Tasking);
  protected readonly form: FormGroup = inject(FormBuilder).group({
    taskingType: [null, Validators.required],
    customTasking: ['', Validators.maxLength(50)],
    taskDescription: ['', [Validators.required, Validators.maxLength(500)]],
    skIncharge: [null, Validators.required],
    hyperlink: [''],
    status: [null, Validators.required],
    dueDate: ['', Validators.required],
    customStatus: [''],
  });
  /** Changes waiting for the user to confirm them. */
  protected pendingRequest: TaskEditRequest | null = null;
  protected isSaving = false;

  protected readonly taskingLabel = taskingLabel;

  ngOnInit(): void {
    this.requireWhenCustom('taskingType', 'customTasking', [Validators.maxLength(50)]);
    this.requireWhenCustom('status', 'customStatus', []);

    const task = this.task();
    if (task) {
      const isKnownTasking = (this.taskings as string[]).includes(task.tasking);
      this.form.patchValue({
        taskingType: isKnownTasking ? task.tasking : CUSTOM,
        customTasking: isKnownTasking ? '' : task.tasking,
        taskDescription: task.taskDescription || '',
        skIncharge: task.skIncharge || '',
        hyperlink: task.hyperlink || '',
        status: isKnownStatus(task.status) ? task.status : CUSTOM,
        customStatus: isKnownStatus(task.status) ? '' : task.status,
        dueDate: task.dueDate ? toDateTimeInput(task.dueDate) : '',
      });
    }
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.value;
    const request: TaskEditRequest = {
      tasking: value.taskingType === CUSTOM ? value.customTasking.trim() : value.taskingType,
      taskDescription: value.taskDescription,
      skIncharge: value.skIncharge,
      hyperlink: value.hyperlink || undefined,
      dueDate: value.dueDate || undefined,
      status: (value.status === CUSTOM ? value.customStatus.trim() : value.status) as TaskStatus,
    };

    if (this.task()) {
      this.pendingRequest = request;
    } else {
      this.create.emit(request);
      this.closed.emit();
    }
  }

  protected save(request: TaskEditRequest): void {
    this.isSaving = true;
    this.taskService.editTask(this.task()!.taskId, request).subscribe({
      next: (task) => {
        this.toasts.show('Task updated successfully!');
        this.saved.emit(task);
        this.closed.emit();
      },
      error: (error) => {
        console.error('Error updating task:', error);
        this.toasts.error('Failed to update task');
        this.isSaving = false;
        this.pendingRequest = null;
      },
    });
  }

  private requireWhenCustom(choice: string, detail: string, validators: Validators[]): void {
    const control = this.form.get(detail)!;
    this.form.get(choice)!.valueChanges.subscribe((value) => {
      control.setValidators(value === CUSTOM ? [Validators.required, ...(validators as [])] : null);
      control.updateValueAndValidity();
    });
  }
}
