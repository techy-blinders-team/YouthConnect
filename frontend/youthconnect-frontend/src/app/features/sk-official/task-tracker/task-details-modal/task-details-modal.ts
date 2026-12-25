import { CommonModule } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { TaskStatus } from '@core/models/enums';
import { TaskResponse } from '@core/models/task.model';
import { ScrollShadows } from '@shared/scroll-shadows/scroll-shadows';
import { formatDueDate, statusClass, statusLabel, taskingLabel } from '../task-display';

/** Everything about one task, with the button for its next status. */
@Component({
  selector: 'app-task-details-modal',
  imports: [CommonModule, ScrollShadows],
  templateUrl: './task-details-modal.html',
  styleUrl: './task-details-modal.scss',
})
export class TaskDetailsModal {
  readonly task = input.required<TaskResponse>();
  /** The name of the SK official in charge. */
  readonly incharge = input.required<string>();
  readonly statusChange = output<TaskStatus>();
  readonly edit = output<void>();
  readonly delete = output<void>();
  readonly closed = output<void>();

  /** The task has not been started. */
  protected readonly isWaiting = computed(() => ['PRIO', 'TODO'].includes(this.task().status));

  protected readonly formatDueDate = formatDueDate;
  protected readonly statusClass = statusClass;
  protected readonly statusLabel = statusLabel;
  protected readonly taskingLabel = taskingLabel;

  protected goToNextStatus(): void {
    this.statusChange.emit(this.isWaiting() ? TaskStatus.IN_PROGRESS : TaskStatus.DONE);
  }
}
