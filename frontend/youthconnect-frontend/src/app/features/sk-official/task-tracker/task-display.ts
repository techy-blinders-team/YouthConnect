import { TaskResponse } from '@core/models/task.model';

const STATUS_CLASSES: Record<string, string> = {
  PRIO: 'status-prio',
  TODO: 'status-todo',
  IN_PROGRESS: 'status-in_progress',
  DONE: 'status-done',
};

/** False for a status that an SK official typed in. */
export function isKnownStatus(status?: string): boolean {
  return (status || '').toUpperCase() in STATUS_CLASSES;
}

export function statusClass(status?: string): string {
  return STATUS_CLASSES[(status || '').toUpperCase()] ?? 'status-custom';
}

export function statusLabel(status?: string): string {
  return taskingLabel((status || '').toUpperCase());
}

export function taskingLabel(tasking: string): string {
  return tasking.replace(/_/g, ' ');
}

export function formatDueDate(date: string): string {
  return new Date(date).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  });
}

/** Finished tasks go last. Within each group the nearest due date comes first and no due date last. */
export function compareTasks(a: TaskResponse, b: TaskResponse): number {
  const isDone = (task: TaskResponse) => Number(task.status === 'DONE');
  const dueTime = (task: TaskResponse) =>
    task.dueDate ? new Date(task.dueDate).getTime() : Number.MAX_VALUE;
  return isDone(a) - isDone(b) || dueTime(a) - dueTime(b);
}
